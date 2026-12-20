cask "mansuicat" do
  version "1.3.0"
  sha256 "08eb66f430bc95fe0eeaaf99c99d8386cf391daa6edc028682a97697bb3a164b"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.dmg"
  name "ManSuiCat"
  desc "Animated desktop companions Man Sui and Lin Pianpian"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
