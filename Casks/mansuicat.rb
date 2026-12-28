cask "mansuicat" do
  version "1.4.1"
  sha256 "061872b2ecfdb07a0eec3040af2492248eb89d4f47aeb8f9bfbc422b18271e7b"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.dmg"
  name "ManSuiCat"
  desc "Animated desktop companions Man Sui and Lin Pianpian"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
