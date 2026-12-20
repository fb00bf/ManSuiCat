"""Finder layout for the drag-to-install disk image, in points."""

app = defines["app"]
files = [app]
symlinks = {"Applications": "/Applications"}
icon = app + "/Contents/Resources/AppIcon.icns"
background = defines["background"]
format = "UDZO"
window_rect = ((190, 160), (600, 372))
icon_size = 104
text_size = 14
icon_locations = {"ManSuiCat.app": (150, 172), "Applications": (450, 172)}
