cask "mansuicat" do
  version "1.2.0"
  sha256 "d08c528f28a95559b02821ab53428774ce3f554f6b1a6992f1000fa7cd9e38ff"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.zip"
  name "ManSuiCat"
  desc "Animated desktop companions Man Sui and Lin Pianpian"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
