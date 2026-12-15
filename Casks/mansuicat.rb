cask "mansuicat" do
  version "1.0.1"
  sha256 "a5e40c0bef1e4ab5190b0b6551ae4ad352b12b8024981a8164e146c445bd303d"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.zip"
  name "ManSuiCat"
  desc "Animated Man Sui desktop companion"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
