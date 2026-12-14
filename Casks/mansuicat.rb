cask "mansuicat" do
  version "0.7.0"
  sha256 "a48f39ad5d1bf5c6bda75ae1db1ab8c43474647c8ecaa05e8479070281dcb9f0"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.zip"
  name "ManSuiCat"
  desc "Animated Man Sui desktop companion"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: ">= :big_sur"

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
