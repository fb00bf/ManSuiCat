import AppKit
import SwiftUI

private struct Outline: Shape {
    let contour: Path
    func path(in rect: CGRect) -> Path {
        contour.applying(CGAffineTransform(scaleX: rect.width, y: rect.height))
    }
}

// Trace oriented boundaries, including detached hearts, paws and hollow parts.
// Each outline is computed once per rasterized frame and shared between pets.
private func trace(_ pixels: UnsafeMutableBufferPointer<UInt32>, _ w: Int, _ h: Int) -> Path {
    let stride = w + 1
    var links: [Int: [Int]] = [:]
    func edge(_ a: Int, _ b: Int) { links[a, default: []].append(b) }
    func solid(_ x: Int, _ y: Int) -> Bool {
        x >= 0 && y >= 0 && x < w && y < h && pixels[y * w + x] >> 24 >= 120
    }
    for y in 0..<h {
        for x in 0..<w where solid(x, y) {
            let a = y * stride + x
            let b = a + 1
            let c = b + stride
            let d = c - 1
            if !solid(x, y - 1) { edge(a, b) }
            if !solid(x + 1, y) { edge(b, c) }
            if !solid(x, y + 1) { edge(c, d) }
            if !solid(x - 1, y) { edge(d, a) }
        }
    }
    var path = Path()
    func mid(_ p: CGPoint, _ q: CGPoint) -> CGPoint {
        CGPoint(x: (p.x + q.x) / 2, y: (p.y + q.y) / 2)
    }
    while let start = links.first?.key {
        var pos = start
        var points: [CGPoint] = []
        var i = 0
        repeat {
            guard let next = links[pos]?.popLast() else { break }
            if links[pos]?.isEmpty == true { links[pos] = nil }
            if i % 5 == 0 {
                points.append(CGPoint(x: Double(pos % stride) / Double(w), y: Double(pos / stride) / Double(h)))
            }
            i += 1
            pos = next
        } while pos != start
        guard points.count >= 3 else { continue }
        path.move(to: mid(points.last!, points.first!))
        for j in points.indices {
            path.addQuadCurve(to: mid(points[j], points[(j + 1) % points.count]), control: points[j])
        }
        path.closeSubpath()
    }
    return path
}
private final class Pose {
    let detail: CGImage
    let shape: Outline
    init(_ bytes: UnsafeMutableRawPointer, _ w: Int, _ h: Int) {
        let px = UnsafeMutableBufferPointer(start: bytes.assumingMemoryBound(to: UInt32.self), count: w * h)
        shape = Outline(contour: trace(px, w, h))
        for i in px.indices {
            let v = px[i]
            let a = (v >> 24)
            if a == 0 { continue }
            let r = (v >> 16) & 255
            let g = (v >> 8) & 255
            let b = v & 255
            // Preserve very dark ink, warm skin and saturated expression marks.
            let dark = r + g + b < a * 3 * 63 / 255
            let skin = r > b + 16 && r > g + 10
            let amount: UInt32 = (dark || skin) ? 235 : (r > 175 && g > 175 && b > 175 ? 130 : 88)
            let red = ((r * amount / 255) << 16)
            let green = ((g * amount / 255) << 8)
            let blue = b * amount / 255
            px[i] = ((a * amount / 255) << 24) | red | green | blue
        }
        let data = Data(bytes: bytes, count: w * h * 4)
        detail = CGImage(
            width: w, height: h, bitsPerComponent: 8, bitsPerPixel: 32, bytesPerRow: w * 4,
            space: CGColorSpaceCreateDeviceRGB(),
            bitmapInfo: [
                .byteOrder32Little, CGBitmapInfo(rawValue: CGImageAlphaInfo.premultipliedFirst.rawValue),
            ],
            provider: CGDataProvider(data: data as CFData)!, decode: nil, shouldInterpolate: true,
            intent: .defaultIntent)!
    }
}
private struct GlassPet: View {
    let pose: Pose
    var body: some View {
        ZStack {
            Color.clear.glassEffect(.regular, in: pose.shape)
            Image(decorative: pose.detail, scale: 2).resizable()
            pose.shape.fill(
                LinearGradient(
                    stops: [
                        .init(color: .cyan.opacity(0.32), location: 0.08),
                        .init(color: .white.opacity(0.04), location: 0.3),
                        .init(color: .white.opacity(0.44), location: 0.36),
                        .init(color: .white.opacity(0.12), location: 0.4),
                        .init(color: .white.opacity(0.25), location: 0.43),
                        .init(color: .clear, location: 0.46),
                        .init(color: .clear, location: 0.62),
                        .init(color: .cyan.opacity(0.16), location: 0.78),
                        .init(color: .white.opacity(0.44), location: 0.96),
                    ], startPoint: .topLeading, endPoint: .bottomTrailing))
            pose.shape.stroke(
                LinearGradient(
                    colors: [
                        .white, .white.opacity(0.94), .white.opacity(0.26), .white.opacity(0.94),
                        .cyan.opacity(0.75),
                    ], startPoint: .topLeading, endPoint: .bottomTrailing), lineWidth: 1.6)

        }.transaction { $0.disablesAnimations = true }
    }
}
private final class Overlay: NSHostingView<GlassPet> {
    override func hitTest(_ point: NSPoint) -> NSView? { nil }
    override var acceptsFirstResponder: Bool { false }
}
@MainActor private var associationKey: UInt8 = 0
@MainActor private let cache: NSCache<NSNumber, Pose> = {
    let store = NSCache<NSNumber, Pose>()
    store.countLimit = 80
    store.totalCostLimit = 20 * 1024 * 1024
    return store
}()
@MainActor @_cdecl("GlassPresent")
public func present(
    _ owner: UnsafeMutableRawPointer, _ bytes: UnsafeMutableRawPointer, _ width: Int32, _ height: Int32,
    _ crop: Int32, _ alpha: Int32, _ id: Int64
) {
    let window = Unmanaged<NSWindow>.fromOpaque(owner).takeUnretainedValue()
    guard let view = window.contentView else { return }
    let key = NSNumber(value: id)
    let pose: Pose
    if let existing = cache.object(forKey: key) {
        pose = existing
    } else {
        pose = Pose(bytes, Int(width), Int(height))
        cache.setObject(pose, forKey: key, cost: Int(width * height) * 4)
    }
    let host: Overlay
    if let old = objc_getAssociatedObject(window, &associationKey) as? Overlay {
        host = old
        if host.rootView.pose !== pose { host.rootView = GlassPet(pose: pose) }
    } else {
        host = Overlay(rootView: GlassPet(pose: pose))
        host.sizingOptions = []
        objc_setAssociatedObject(window, &associationKey, host, .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
        view.addSubview(host, positioned: .above, relativeTo: nil)
    }
    host.frame = NSRect(
        x: 0, y: view.isFlipped ? -CGFloat(crop) : 0, width: CGFloat(width) / 2, height: CGFloat(height) / 2)
    window.alphaValue = CGFloat(alpha) / 100
}
@MainActor @_cdecl("GlassRemove")
public func remove(_ owner: UnsafeMutableRawPointer) {
    let window = Unmanaged<NSWindow>.fromOpaque(owner).takeUnretainedValue()
    let host = objc_getAssociatedObject(window, &associationKey) as? Overlay
    host?.removeFromSuperview()
    window.alphaValue = 1
    objc_setAssociatedObject(window, &associationKey, nil, .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
}
