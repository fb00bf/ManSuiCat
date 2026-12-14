cask "mansuicat" do
  version "0.8.0"
  sha256 "d0f5e2e42b63e6e2afdea925c6b2da44929097585c917c0c821e92764cc8d009"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.zip"
  name "ManSuiCat"
  desc "Animated Man Sui desktop companion"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
