cask "mansuicat" do
  version "1.3.1"
  sha256 "69ac4b8bab66e5b6dad3aca994513b4bde88beacd120fd4b75b9a887b59cfb7d"

  url "https://github.com/fb00bf/ManSuiCat/releases/download/v#{version}/ManSuiCat-#{version}-macos-arm64.dmg"
  name "ManSuiCat"
  desc "Animated desktop companions Man Sui and Lin Pianpian"
  homepage "https://github.com/fb00bf/ManSuiCat"

  depends_on arch: :arm64
  depends_on macos: :big_sur

  app "ManSuiCat.app"

  zap trash: "~/Library/Application Support/ManSuiCat"
end
