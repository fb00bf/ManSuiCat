cask "mansuicat" do
  version "1.4.0"
  sha256 "a8ce6a65f451e9b7ab278ad20b9393df047c2d506fa3b1b011998f1895c4a1da"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.dmg"
  name "ManSuiCat"
  desc "Animated desktop companions Man Sui and Lin Pianpian"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
