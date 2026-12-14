cask "mansuicat" do
  version "0.9.0"
  sha256 "5c38001ab884c6805bc223cc0ad19c0f9931b307995424ccfc0277a2e8afc497"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.zip"
  name "ManSuiCat"
  desc "Animated Man Sui desktop companion"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
