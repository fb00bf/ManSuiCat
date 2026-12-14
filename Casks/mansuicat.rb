cask "mansuicat" do
  version "1.0.0"
  sha256 "8715bf964ff0ca044d17a51b4ced38bec49bfb18a2181b7e7ad22ce4feb801ce"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.zip"
  name "ManSuiCat"
  desc "Animated Man Sui desktop companion"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
