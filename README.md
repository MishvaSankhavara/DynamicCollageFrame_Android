# Photo Collage App 📸

A full-featured Android Kotlin photo collage app with gesture-based editing.

## Features

- **Image Selection**: Select 2–15 images from the gallery
- **Smart Layouts**: 3–6 layout options per image count (2–15 images), covering:
  - Side by side, top/bottom, feature cells, grids, mosaics, and more
- **Interactive Editor**:
  - **Tap** a photo cell to select it (blue border + corner handles)
  - **Pinch** to zoom in/out within the frame
  - **Drag** to pan/reposition the image inside its frame
  - **Double-tap** to reset a photo to its default center-crop position
  - **Tap background** to deselect
- **Always-valid layout**: Images are clamped so they always fill their frame — no empty edges
- **Save to Gallery**: Saves as JPEG to `Pictures/PhotoCollage/`

## Architecture

```
com.photocollage/
├── MainActivity.kt              — Launcher + permission handling
├── LayoutSelectorActivity.kt    — Layout grid picker
├── CollageEditorActivity.kt     — Main editor screen
├── model/
│   └── CollageData.kt           — Data classes (FrameLayout, CollageLayoutTemplate, CollageCell)
├── view/
│   ├── CollageView.kt           — Custom canvas: drawing + gesture handling
│   └── LayoutPreviewView.kt     — Thumbnail previews in the picker
├── util/
│   ├── CollageLayoutGenerator.kt — 50+ layout templates for 2–15 images
│   └── BitmapUtils.kt            — Bitmap loading, matrix init, clamping
└── adapter/
    └── LayoutAdapter.kt          — RecyclerView adapter for layout selection
```

## Gesture Details (CollageView)

- Uses `ScaleGestureDetector` for pinch-to-zoom with correct pivot point
- Manual `MotionEvent` tracking for smooth single-finger drag
- `BitmapUtils.clampMatrix()` enforces:
  1. Minimum scale = max(frameWidth/bitmapWidth, frameHeight/bitmapHeight) — covers frame
  2. Translation bounds — image can't be panned to expose empty space

## How to Build

1. Open in Android Studio (Hedgehog or newer)
2. Sync Gradle
3. Run on device or emulator with API 26+

## Requirements

- Android API 26+ (Android 8.0)
- Permissions: `READ_MEDIA_IMAGES` (API 33+) or `READ_EXTERNAL_STORAGE`
