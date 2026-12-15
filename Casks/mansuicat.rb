cask "mansuicat" do
  version "1.1.0"
  sha256 "d4332b0f1bcf9b70a8fd6cbe3277f8689b7dd397eb9cbc134f543d4ba2928cd5"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.zip"
  name "ManSuiCat"
  desc "Animated Man Sui desktop companion"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
