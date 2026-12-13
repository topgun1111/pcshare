# LANShare change log

<!-- USER-FACING list. The app's update dialog shows it BEFORE the download button; CI publishes the TOP "## " section below as the GitHub release body. -->
<!-- RULE: every session that changes the app adds a NEW section at the TOP (below this note). Never edit older sections. Plain words, one line per change, no file names. -->
<!-- Release checkpoint 2026-11-28: v2.534 (178e488) includes BOTH the "Search, Office and secure viewer consistency" and "Native theme consistency" sections below. The intermediate build was cancelled; CI published only the top section in the release body. Historical entries are preserved. This docs-only sync does not add a user-visible change section. -->
<!-- Section format: "## YYYY-MM-DD - short title", then any of "### Added", "### Removed", "### Changed", "### Fixed" with "- " bullets. -->



## 2026-12-13 - Gallery copy dates

### Fixed

- Photos and videos copied into a PCShare album keep their original file dates, so they sort under the same dates on the receiving device.

## 2026-12-11 - Message send confirmation

### Added

- Messages shows “Sent to” with the device name and the full date and time after a successful send, even when you send the same text twice.

## 2026-12-11 - Recycle Bin deletion progress

### Changed

- Empty bin and Delete forever show a visible progress card with deleted items, size, elapsed time, and the current item.
- Cancelling shows how many items were deleted before the operation stopped.

## 2026-12-11 - Photo position during selection

### Changed

- The live photo position stays visible while you select photos and scroll.

## 2026-12-11 - Photo gallery position

### Added

- Photo albums show your current position and return to it when reopened in the same app session.

## 2026-12-11 - Larger gallery selection buttons

### Changed

- Photo and video galleries now use the same larger selection buttons and icons as File Manager after a long press.

## 2026-12-11 - Printer list Back button

### Fixed

- Android Back closes the printer list first and keeps your current Gallery or File Manager page open.

## 2026-12-08 - Faster photo doodles

### Added

- Use a translucent Marker with five thickness settings. Pick colors directly from the toolbar and reuse your last pen and marker settings.
- Pinch or pan with two fingers while doodling, undo and redo changes, and tap with the Eraser to remove a stroke.
- Send annotated photos to a connected PC or phone, share to other apps, and reopen unfinished drafts for regular photos.

### Changed

- Open Doodle from the photo viewer’s pencil, alongside Crop, rotate & resize.

## 2026-12-07 - Photo doodles

### Added

- Choose Doodle from the photo viewer menu to draw on a photo with your finger or stylus. Pick a pen color and width, undo marks, and save an annotated copy.

## 2026-12-06 - Gallery photo fit

### Fixed
- Gallery photos open centered at the largest size that fits the screen without cropping, even when the interface size changes.

## 2026-12-04 - Vault transfer interruption recovery

### Added
- Recover interrupted move, copy and restore operations after unlocking; see completed and remaining selections and choose Resume or Discard recovery.
- Save encrypted transfer checkpoints and automatically clean up recorded incomplete restore files at app startup or unlock.
- Open recovery directly from a cancelled or failed vault progress card. Hide unfinished restore staging files from network and file-manager access.
- Keep background vault jobs covered by the existing foreground service and a temporary wake lock.

### Fixed
- Verify existing copies before reusing them on retry, avoiding unnecessary duplicates.
- Reconcile an interrupted final restore only when the saved file matches the authenticated vault content.

## 2026-12-04 - Stable release with vault progress

### Added
- See file and batch progress, size, speed, remaining time, and errors when moving files into the vault or restoring them.
- See when each file is being encrypted, decrypted, or verified. Cancelling mid-file keeps that file’s source copy.

### Changed
- Use one stable update channel for both Main and Lite and support upgrades from installed Preview builds.
- Bring Preview’s interface improvements to stable, including better Wi-Fi and Tailscale discovery, gallery stability, and folded-screen dialogs.

## 2026-12-04 - PCShare Main and Preview consolidation

### Added
- Show detailed vault move and restore progress, including encryption, verification, file counts, and errors.
- Keep sharing available through a persistent Android notification and open shared text directly as a message draft.

### Changed
- Bring Preview's Lumen interface and accessibility improvements to the Main app.
- Keep partial updates available from both recent Main and Preview builds.

### Fixed
- Refresh PC and printer discovery on Wi-Fi and Tailscale.
- Reduce memory use in large galleries and prevent accidental fast scrolling.
- Fit update dialogs and file controls on narrow and folded screens.

## 2026-12-04 - Vault transfer progress

### Added
- See overall and per-file progress, file counts, speed, and estimated time when moving files into the vault or restoring them.
- See which step is running, including encryption, decryption, and verification, with clearer errors for failed files and partial results.
- See live byte progress and timing when adding files through the Android picker or share sheet.

### Fixed
- Cancelling during a vault file’s write or verification stops the transfer and preserves its source copy.

## 2026-12-03 - Device discovery

### Fixed

- Rescans use the current Wi-Fi and Tailscale addresses after a network change.
- The file browser keeps Devices available when the list is empty, so you can scan again.
- Send to PC shows Windows PCs as they are discovered, even when they respond after the picker opens.

## 2026-12-01 - Large gallery stability

### Fixed

- Release off-screen gallery thumbnails while retaining scroll position and selection.
- Limit thumbnail memory use and discard stale thumbnail requests during fast scrolling.
- Avoid loading full-size originals merely to generate album thumbnails.
- Clean up crashed or closed WebViews instead of retaining their resources.
- Reduce repeated album-wide allocations when selecting images.

## 2026-12-01 - PC Print discovery over Tailscale

### Added

- Add a PC Print server directly by its LAN or Tailscale IPv4 address.
- Remember verified printing servers and retry them independently of file sharing.

### Fixed

- Discover PC Print even when SMB or the general device list is offline.
- Refresh the printer picker automatically as printing servers become reachable.
- Report why a saved PC Print server is unavailable in the picker and print log.

## 2026-11-30 - File list scrolling

### Fixed

- Stop normal scrolling from accidentally activating the fast-scroll handle in file lists, including ZIP contents and the PDF viewer.
- Keep the scroll position steady when grabbing the fast-scroll handle.

## 2026-11-29 - Persistent sharing notification

### Fixed

- Ask for notification permission before opening the storage and battery settings.
- Show the sharing notification as soon as sharing starts and refresh it when notifications are enabled.

### Added

- Open Android notification settings from PCShare Settings.

## 2026-11-29 - Share text and links to Messages

### Changed

- Open Messages with text or links from the Android share sheet already in the text box.
- Keep existing draft text when another share arrives. Tap Send when it is ready.

## 2026-11-29 - Update dialog on folded screens

### Fixed

- Keep the update dialog, release notes and action buttons inside the screen when folded or resized.

## 2026-11-29 - Faster album reopening

### Changed

- Reopen recently viewed photo and video albums from memory while checking for changes in the background.
- Build the first screen of thumbnails ahead of the rest, with fewer tiles to prepare up front.

## 2026-11-29 - Prerelease launcher icons

### Added

- Show a diagonal PRE label on the Full and Lite prerelease icons, including Android themed icons.

## 2026-11-28 - File action feedback placement

- Keep deletion feedback and its Undo action above the floating New button.

## 2026-11-28 - Restore file selection on resume

- Refresh selected rows and the action bar when the app returns from the background, without requiring a tap.

## 2026-11-28 - File selection button alignment

- Keep the larger selection buttons and give their labels a single line so icons stay aligned.

## 2026-11-28 - Rendering performance test

- Add a scrollable test panel, a ten-second run with start and finish cues, and keep the latest report across restarts.

## 2026-11-28 - Floating New button

- Let file rows scroll behind the floating New button. Leave room to scroll the last row above it using the button's actual bounds.

## 2026-11-28 - File selection layout

- Align the bottom of the native file list with the visible selection dock, including when the interface or viewport size changes.

## 2026-11-28 - Pull-to-refresh and error logs

- Pull-to-refresh works before the PC Share and print queue overlays have been opened.
- WebView diagnostics include an allowlisted JavaScript error type and column when available.
- Interrupted ping replies and unreachable printer probes no longer appear as internal app failures in Error Logs.

## 2026-11-28 - PC gallery connection recovery

### Fixed
- Allow saved PCs to open the gallery even if the background reachability check failed; use the actual SMB album request instead.
- Show retryable errors and retain prior results when refresh fails; prevent stale requests and immediate retry loops.
- Surface SMB transport failures instead of caching an empty Pictures scan.

## 2026-11-28 - Adaptive interface and text size

### Added
- Preview interface size and text size together before applying settings.

### Fixed
- Move secondary toolbar actions into More on narrow panes, and keep the clipboard and settings buttons readable.
- Reduce grid columns when there is not enough space for the chosen text size without overwriting saved column preferences.

## 2026-11-28 - Compact toast messages

### Fixed
- Make routine confirmations compact and dismiss them after 1.8 seconds instead of 3 seconds.
- Keep the toast above the bottom action bar and shorten copy and cut confirmations; Paste here remains available.
- Keep longer error, Undo and transfer progress notifications available when needed.

## 2026-11-28 - Home screen text overflow

### Fixed
- Keep storage usage and free space inside their card, including in narrow split-screen panes and with larger text.
- Let the home screen scroll instead of squeezing Browse and Network and tools content.

## 2026-11-28 - Device discovery sheet

### Fixed
- Show newly found devices while the Devices sheet stays open.
- Retry a scan or open Windows SMB setup directly from the Devices sheet.

## 2026-11-28 - Viewer transitions and list memory

### Fixed
- Release inactive blur buffers and clean up thumbnails when the file browser closes.
- Discard unused viewer transition snapshots and use the standard animation when a secure window opens a viewer.

## 2026-11-28 - Consistent Lumen spacing and dialogs

### Changed
- Use shared Lumen spacing in the home screen and media preview.
- Apply the shared warning and information styles to Restore and Rendering performance dialogs.

## 2026-11-28 - Terminal readability and notifications

### Changed
- Make terminal text easier to read in Campbell, Classic black, and PowerShell blue.
- Announce the selected terminal colour scheme and give text-size controls clearer labels.
- Use the app edition's notification accent for incoming PC files and distinguish progress from completed jobs.

## 2026-11-28 - Prerelease updates and secure viewer polish

### Added
- Check for prereleases from the update dialog. Installed previews check for newer builds automatically.
- Download matching partial updates for Full and Lite previews on Wi-Fi and mobile data.

### Changed
- Match the secure player's seek bar and time labels to Lumen.
- Use a black stage and consistent page spacing in the secure PDF reader.
- Make the Phone log and PC log tabs focusable and announce which tab is selected.

## 2026-11-28 - File browser and accessibility refinements

### Changed
- Keep filename extensions visible in narrow rows and grid captions.
- Put extra file actions in More and keep them reachable on narrow screens or with larger text.
- Honor Android's haptics setting and use short fades with Reduce motion.

### Fixed
- Keep notice actions available when several notices are grouped together.
- Keep refresh and scrubber gestures consistent when screen density changes.
- Announce file selection and transfer progress to screen readers and restore focus after dialogs.

## 2026-11-28 - Accessible fields and selection controls

### Fixed
- Use the keyboard to clear fields or show and hide passwords, with larger touch targets.
- Keep the checked switch marker readable across themes and avoid submitting a dialog during text composition.
- Enable arrow-key selection in segmented controls and expose checked states in View Options and gallery groups.

## 2026-11-28 - Button feedback

### Fixed
- Use consistent button colors and feedback for keyboard focus, hovering, pressing and disabled actions.
- Show progress while selected actions are starting without moving their labels or changing the layout.

## 2026-11-28 - Glass and transparency

### Fixed
- Keep panels opaque when Reduce transparency is enabled or a secure window is active.
- Reduce unnecessary blur when dialogs open and use the appropriate blur strength for each panel.

## 2026-11-28 - Responsive Sort dialog

### Fixed
- Keep all nine sort options reachable at large text sizes and in small windows.
- Use the same responsive dialog styling for Sort and preserve private-window restrictions in native sheets.

## 2026-11-28 - Large text layout

### Fixed
- Give larger text room to wrap in the file browser, gallery, Universal Search and Settings.
- Keep action labels and dialog details readable when the phone or app enlarges text.

## 2026-11-28 - Lumen contrast

### Fixed
- Keep text readable on translucent panels, including over very bright or very dark content.
- Make selected files and filters easier to distinguish and improve text contrast on colored buttons.

## 2026-11-28 - Search, Office and secure viewer consistency

### Fixed
- Increase search filter and toolbar touch targets and keep selection actions reachable on narrow screens.
- Preserve selected search filter colors and expose their selected state.
- Use shared icons for Office back and search actions.
- Correct secure text viewer spacing and improve settings switch and section labels.

## 2026-11-28 - Native theme consistency

### Fixed
- Preserve readable note and storage selection colors instead of overriding them on resume.
- Align image editor and PDF viewer actions with shared button styles and minimum touch heights.
- Unify print-log action buttons and keep the action row scrollable on narrow screens.

## 2026-11-28 - Native display and touch alignment

### Changed
- Refresh native file rows, gallery cells, header, chrome and drawer scaling when display density changes.
- Align native overlays to the current WebView viewport and correct swipe coordinates in resized windows.
- Keep the search field intact through keyboard resizing and cancel obsolete keyboard-show requests.

## 2026-11-27 - Foldable viewer and dialog stability

### Changed
- Preserve image zoom and visible focal point when the viewer changes size.
- Cancel stale video zoom animations and adapt video pan to the resized viewport without restarting playback.
- Refit open dialogs and view-options sheets as the host window resizes.

## 2026-11-27 - Foldable viewport stability

### Changed
- Preserve the visible native file or gallery row during layout reflow and compatible folded/unfolded view changes.
- Coalesce repeated resize notifications and avoid album thumbnail rebuilds when the decode tier is unchanged.
- Preserve loaded album position and selection when a higher or lower thumbnail tier is needed.

## 2026-11-27 - Partial-first updates on every connection

### Changed
- Prefer partial updates on Wi-Fi, mobile data and other networks.
- Ask before downloading the full APK if a compatible partial update cannot be used.
- Show the partial package size separately from the reconstructed installation APK size.

## 2026-11-27 - Rendering performance diagnostics

### Added
- Run a five-second window frame-time test from Error Logs, including native file browser rendering.
- Review and copy frame-time percentiles, over-budget frames, lost reports and display conditions without continuous monitoring.

## 2026-11-27 - Adaptive rendering performance

### Improved
- Suspend live native backdrop capture during list drag/fling; restore glass on idle.
- Reuse blur effects, player gradients and scrim shaders; avoid redundant icon invalidations.
- Limit cosmetic loading animation redraws and honor battery saver and reduced motion.
- Disable animated blur kernels in WebView transitions; extend scroll fallback to dock and gallery chrome.
- Add CI performance source guards.

## 2026-11-27 - Accessibility foundation

### Improved
- Text size up to 200%, honoring larger system font settings without compounded scaling.
- Shared native and web dialog accessibility, keyboard navigation for canvas controls and independent focus management for sheets and dialogs.
- List rows grow with text size, dialog actions stack at large font sizes, and viewer auto-hide rechecks touch exploration.
- Added accessibility source regression checks.

## 2026-11-27 - Lumen split buttons

### Added
- Split actions in Create new, Edit archive and saved Print space layouts.
- Accessible dropdowns that fit the current window, open above the button when needed and close with Back, Escape or outside taps.
- Automatic layout regression checks for narrow, folded and wide viewports.

## 2026-11-27 - Lumen video player chrome

### Fixed
- The video stage stays black; the control panels follow the selected Lumen palette and glass fallback.
- Playback uses a 56 dp gradient play button, canonical icons and 48 dp action targets; narrow windows scroll the action row rather than shrink controls.
- Seek bar shows buffering and current position, supports accessibility and directional keys, and uses theme typography.
- Respect reduced motion and screen-reader settings when hiding playback controls.

## 2026-11-27 - System bar consistency

### Fixed
- System bars retain each screen's own colours when resuming, switching themes or returning from a viewer.
- Status and navigation icons use contrast against their actual background; older Android versions retain readable navigation icons.
- Viewers preserve immersive controls and use a contrast-safe scrim over moving media; notes and storage themes retain their own colours.
- Added an automated system-bar ownership regression check.

## 2026-11-27 - Shared native button styling

### Fixed
- Standardized native button roles, including gradient primary and danger actions, outlined alternatives, quiet dismissals and disabled states.
- Prevented the global theme from overwriting custom ripple controls and compound buttons.
- Updated Vault, messaging, error logs, storage, search indexing and live print controls; dialogs use the same button engine.
- Added a native button regression check to release builds.

## 2026-11-27 - Shared Lumen snackbars

### Fixed
- Vault feedback uses the shared snackbar; only safe generic notices from closing screens or background actions use the Android fallback.
- File-browser feedback keeps its Undo and other actions, semantic icons and countdown instead of being replaced by a text-only overlay.
- Native snackbars respect accessibility timeout, dismiss with their host screen, appear in tracked dialogs and use contrast-aware semantic glyphs.
- Added a build-time check for direct platform-toast regressions.

## 2026-11-27 - Shared Lumen dialogs

### Fixed
- Native dialogs use the glass-quality settings with readable opaque fallbacks; secure screens remain opaque and screenshot-protected.
- Dialog actions use clearer dismissal, alternative and destructive styles on both native and page screens.
- Archive dialogs use shared buttons and responsive wrapping; update prompts use the app icon and offer expandable error details.
- Vault and Error Logs notices have meaningful semantic icons.

## 2026-11-27 - Consistent Lumen typography

### Fixed
- Shared native dialog and snackbar text now uses the selected app font and the intended regular or semibold weight.
- Vault, encrypted text viewer/editor, Error Logs and update screens use named typography roles, including monospace text and password/code fields.
- Native file-list and gallery text uses the shared size scale and selected font more consistently.

## 2026-11-27 - Wi-Fi and mobile update policy

### Changed
- Wi-Fi downloads the complete APK; mobile data and other connections prefer smaller matching patches.
- If a patch is unavailable or fails, the app asks before downloading a complete APK using mobile data.
- Normal full APK downloads stay on Wi-Fi, preventing automatic mobile-data fallback if Wi-Fi disconnects.

## 2026-11-27 - Partial updates

### Added
- Download only the changed APK data when an exact matching Full or Lite patch is available.
- Verify reconstructed APK integrity, app identity and signing certificate before offering installation; automatically use the full APK if the patch is unavailable or fails.
- Interrupted downloads can resume on retry when the release server supports byte ranges.

## 2026-11-26 - Automatic error logs

### Added
- Settings > Error Logs: review persistent app diagnostics, refresh the screen and export retained logs to a chosen storage location.
- Automatic logging of crashes, background-job failures, network errors, transfer and printing failures, WebView errors and handled application exceptions. Private on-device storage with automatic rotation; no automatic upload.

## 2026-11-26 - Remote gallery copy reliability

### Fixed
- Copying selected photos and videos from another device no longer needs a separate file-list request for every item or uses the shared clipboard.
- Failed source lookups remain eligible for Resume, copied media is registered with Android, and tapping a failed task shows its error and affected files.
- Interrupted remote reads reject invalid byte ranges instead of risking damaged copies.

## 2026-11-24 - File attachments in messages

### Added
- Attach one or several files directly from the Messages screen using the paperclip button next to Send.
- Send attachments to the selected Windows PC or Android device using the existing PCShare file-transfer connection; received files continue to appear under Downloads/pcshare.
- File-picker transfers share the regular transfer progress, pause, and cancel controls. Files from providers without known sizes are streamed through temporary on-device storage instead of being loaded into memory.

## 2026-11-20 - Text box icons fixed

### Fixed
- Text boxes no longer show the words "[object SVGSVGElement]" at the right edge: the clear (x) button, the show / hide password eye and the three-dot button of split buttons now show their icons.
- In Phone Explorer sharing, the Port and Shared folders boxes show their name once, inside the box, instead of repeating the value above it.

## 2026-11-20 - Text inbox looks like the PC window

### Changed
- The text inbox now looks like the PC window: every message is a full-width band with a coloured edge (received in the theme colour, sent in blue), each message a slightly different tint, and its own Copy button.
- Messages are shown with formatting (headings, lists, quotes, tables, bold, links). Code, fenced or pasted without fences, appears as a card with the language name, line numbers, colours and its own Copy button; long code starts collapsed.
- The input row matches the PC: a prompt sign, a flat box, Paste and Send.

### Added
- Long-press a message: Copy code, Show as code, Show as plain text, Reset view.

## 2026-11-20 - Text sharing separated from printing, no limits, easier PC finding

### Added
- The phone finds a PC running LANShare Text by itself, on Wi-Fi and over Tailscale: the PC announces itself and the phone answers, so sending works both ways without typing an address.

### Removed
- Text size limits: texts of any length can be sent and received, and the text inbox no longer drops old texts.

### Fixed
- A damaged or cut-off archive (ZIP, 7z, RAR, TAR) now says so in plain words - what is wrong and what to do - instead of showing a web address or a technical error. The download card also explains why a download failed (file not found, device not answering, connection lost).

### Changed
- PC text sharing now uses its own ports and the separate LANShare Text program (lanshare_text.py); pcprint.py only prints. Run the new lanshare_text.py on the PC.

## 2026-11-17 - PDF page cache for every PDF

### Changed
- The PDF reader now builds its page cache for every PDF, whatever its size (before: only 10 MB or bigger). You can still raise the limit in Settings > PDF page cache.

## 2026-11-17 - Live photo and video gallery

### Added
- Gallery and Videos update by themselves: a new photo or video (camera, screenshot, download, another app, PC) appears in the album list and in an open album within a second, and deleted ones disappear. No pull-to-refresh needed.

### Changed
- Thumbnails load faster while scrolling fast: fewer pictures are decoded at once and the same thumbnail is never made twice.

## 2026-11-16 - Live PCs in the Remote shell list

### Changed
- Remote shell > Connect: a PC that is online shows a green, blinking chip, just like in the device list. A PC that does not answer shows a steady light red chip and is listed below the live ones.

## 2026-11-14 - Picture details and location

### Added
- Image viewer: pull a picture up to see all its details (camera, exposure, date, size, format, XMP and every other tag stored in the file).
- If the picture has GPS data, the details show the coordinates, altitude, direction and time, with buttons to open the spot in Google Maps, copy the coordinates or share the map link.
- Menu > Details opens the same sheet. Back, a tap above the sheet or pulling its title bar down closes it.

## 2026-11-14 - New main menu

### Changed
- Main menu: Network and tools is now one clean list (SMB Shares, FTP servers, Cloud servers, Remote shell, Vault), so everything fits on one screen.
- Main menu icons are bigger, bolder and easier to recognise, with soft tonal colours.
- Vault now has its own colour, different from Downloads.

## 2026-11-14 - Theme and Lumen consistency

### Fixed
- Pop-up messages (toasts) were unreadable in the Windows 11 Light and Ubuntu Light themes.
- Buttons on Inbox, PDF viewer, Storage and Print screens are now readable in every theme.
- Native screens now agree with the page on whether a theme is dark or light, including mid-tone custom themes.
- Text fields, menus and progress bars are now dark in dark themes.
- The check mark on colour swatches in the text editor is always visible.
- Cancel, Keep both and other secondary dialog actions are now real buttons instead of bare text, in every theme (they were plain text in Ubuntu Orange).

## 2026-11-14 - Video player volume and rotation, vault creation fix
### Changed
- Video player: swiping for volume now changes only the app's own volume, not the phone's media volume
- Video player: the last video rotation you chose is remembered for the next videos
### Fixed
- Creating a vault no longer shows a "could not create" error right after you set the password

## 2026-11-14 - To vault works when the vault is locked
### Added
- Video player: double tap in the middle of the screen zooms into that point (double tap again to go back); left and right double taps still skip 10 seconds
- Video preview in the file manager: the same double tap zoom, plus pinch zoom
### Changed
- Inside the vault the settings button now opens Vault settings
- After "To vault" the app reminds you to empty the phone's own recycle bin (some phones, e.g. Vivo, keep deleted originals for 30 days); it can be switched off
- The vault folder is now also hidden and protected in Root mode, and whole storage folders can no longer be deleted or moved there
### Fixed
- "To vault" on a locked vault now opens the unlock screen and locks your selected files automatically afterwards; no need to select them again

## 2026-11-14 - Vault: add from other apps, restore, safer storage
### Added
- Share sheet "Add to Vault": send files, many files or text from any app straight into the vault
- Vault menu: add files or a whole folder from other apps (Drive, Downloads, USB...), copy or move
- Restore: put vault items back where they came from (never overwrites, vault copy removed only after the restored file is checked)
- Vault settings: Check vault integrity
### Changed
- The vault remembers the original place of locked items
- Files are re-read and verified before an original is deleted when moving into the vault
- After a reinstall the app asks for all-files access instead of offering a new vault
### Fixed
- Files the vault index did not know are now recovered into "Recovered files" instead of being deleted

## 2026-11-14 - Vault opens as a normal file manager
### Added
- The Vault tile in the Main menu now opens the normal file manager in vault mode. It shows only what is inside the vault, and the screen cannot be captured.
- Copy, cut, paste, rename, new folder, delete, search and details work inside the vault like anywhere else, also between this phone and the vault.
- New "Import files and folders from the phone" in vault mode: pick items on the phone, then Import (originals stay) or Move in (originals are deleted once copied). Folders keep their structure.
- Vault screen: new "Add folder" button imports a whole folder, and the file manager has a new "To vault" button that copies the selected items into the vault and keeps the originals.
### Changed
- Inside vault mode, Share, Open with, Print, Zip and similar actions are hidden so nothing leaves the vault by accident.
- If the vault locks while it is open in the file manager, you are taken back to the Main menu.
- Photos and videos show plain icons for now.

## 2026-11-13 - Vault: your normal photo viewer, video player and editor, plus a photo gallery
### Added
- The vault now shows photos and videos as a thumbnail gallery (thumbnails are never saved on the phone).
- Photos in the vault open in the normal photo viewer: swipe, pinch and double-tap zoom, slideshow, details, text on picture and delete. Edit (crop, rotate, resize) saves the result back into the vault, as a copy or replacing the original.
- Videos in the vault play in the normal video player: seek, speed, audio tracks, subtitles from the same folder, aspect ratio, zoom, brightness and volume gestures, previous / next, resume where you stopped.
- Music in the vault plays directly from the vault.
- PDF files inside the vault now open directly in a viewer (Android 8 and newer). Nothing is saved on the phone and pages are never cached.
### Changed
- Inside the vault, Share, Print space and picture-in-picture are switched off so nothing can leave it by accident. Use Export to Download to take a file out.
- Playback stops when you leave the screen, and closes by itself when the vault locks.
- Vault locking progress and error messages are now also shown in Turkish.

## 2026-11-13 - Vault recovery and isolation hardening
### Fixed
- Replacing a recovery code, recovery key file or split shares no longer invalidates the previous recovery method until the new copy has been saved and confirmed.
- The vault is also protected from symbolic links that point into its encrypted folder.
- Vault files cannot be moved into the recycle bin or modified as ZIP / archive sources.
- Decrypted vault data and file names are kept out of transfer notifications while the vault is open.
- Removed originals are purged from MediaStore before the gallery refresh completes.


## 2026-11-13 - Bigger selection menu
### Changed
- The buttons in the menu that appears when you select files are bigger (larger icons, text and touch area).
- Zip has a new icon: a file with a zipper.
- The Cancel and Create buttons in the Create archive window are now clear, bigger buttons.

## 2026-11-13 - Vault locks itself everywhere
### Changed
- The vault now locks when the screen turns off or when you leave LANShare, on every screen (not only inside the Vault).
- Files you lock disappear from Gallery at once.
- Text copied while the vault is open is never sent to your PC by clipboard sync.
- Temporary decrypted files are wiped on lock and when the app starts.

## 2026-11-13 - Vault on the main menu
### Added
- New Vault tile on the main menu: create a password, unlock, add files, make folders, rename, export or delete. Fingerprint comes later.

### Fixed
- Fixed a build error in the vault recovery key file code.

## 2026-11-13 - Safer file sharing
### Changed
- The PC file server (FTP) now locks out a device for a while after repeated wrong PINs, even if it reconnects.
- New FTP PINs are generated more securely, and data connections only accept the device that logged in.
- Files hidden in the upcoming vault are never listed, scanned, shared or opened from outside the app.

## 2026-11-12 - Video player: pinch zoom and turn buttons
### Added
- Pinch to zoom the video (up to 8x); drag with one finger to move it while zoomed, double tap to go back to fitted.
- The "turn video left" and "turn video right" buttons are back on the control row.

## 2026-11-09 - Tighter top bars
### Changed
- The top bar, the path row and the sort / summary row of the file list are shorter, so more of the screen is left for your folders.


## 2026-11-09 - White screen after unlock
### Fixed
- Locking the phone while the app is open and unlocking it no longer sometimes shows a blank white screen until you touch it: the screen is redrawn as soon as the app comes back.

## 2026-11-09 - New archive icon
### Changed
- The Zip button and archive file icons now show a stack of three books tied with a strap, like WinRAR, instead of the plain archive box.

## 2026-11-09 - Picture viewer: smooth, permanent turn
### Fixed
- Turning a picture with two fingers no longer flickers: it turns smoothly and settles on the nearest 90° without a jump.
### Changed
- A turn made in the picture viewer (↻ button, More menu or two-finger twist) is now saved to the picture itself, so the gallery and other apps show it turned too. JPEG and WebP are not re-encoded (no quality loss). Pictures on other devices, in archives or in unsupported formats are still turned for viewing only.

## 2026-11-09 - Pictures from archives
### Added
- Pictures and PDFs inside ZIP, RAR, 7z and TAR archives can now be added to Print space (select them, tap To Print space; also from the picture viewer's More menu).
### Changed
- Turning a picture with the finger in Free placement now steps in multiples of 90° (corner dot and two-finger turn).
- Print space: ↺ 90° and 90° ↻ buttons are always shown first in Free placement (they also turn several marked pictures at once) and next to every picture or slot in the normal grid.
- Picture viewer (gallery): new ↻ button in the top bar and Rotate left / right 90° in the More menu; a two-finger twist turns the picture too and snaps to the nearest 90° when you let go. The turn is for viewing only, the file is not changed.
### Fixed
- Pictures inside archives now show a small preview in the list instead of a plain PNG / JPG tile.

## 2026-11-08 - Original app icon back
### Changed
- The app icon is the original white L with signal arcs again: orange for the full app, light purple for Lite.

## 2026-11-08 - Lumen native clean-up
### Changed
- The action bar in Print space and the galleries now has the same larger buttons and spacing as the file browser's bottom bar.
- Office viewer, text editor, Storage analyzer and the search screens now draw edge to edge under transparent system bars.
- Overlays, shadows and status colours in native screens use the shared Lumen tokens; spacing and touch targets sit on the 4 dp grid.

## 2026-11-08 - Lumen completion pass
### Changed
- Native dialogs now follow the same 360 dp simple / 560 dp rich width limits as page dialogs, including fold and unfold changes.
- Video and image viewers now return to the thumbnail of the item currently shown when that thumbnail is visible in the underlying list.
- PDF files opened from the native list now use the same thumbnail-to-viewer transition.
- The video controls use a soft bottom fade, and the New button gets a restrained theme-colour halo.
- On wide windows, native view-options sheets float in the centre; grid columns now respond to the space left beside the permanent drawer.
- Native pull-to-refresh now uses a custom Lumen circle that grows with the pull and spins while refreshing.
- Button press, focus, hover, drag and disabled states now use the shared Lumen state tokens.
<!-- The developer-level detail goes to HANDOVER.md section 14; this file is only what the owner sees on the phone. -->

## 2026-11-08 - Lumen finishing pass: scrollbars and job cards
### Changed
- Simple dialogs are narrower; dialogs with extra details or choices have more room.
- Scrollbars are thin and quiet, appear while scrolling, then fade away. Long lists remain fast-scrollable.
- A completed job keeps its details briefly, then folds into the small success bubble.
- Opening a video from the video gallery now grows it out of the tapped thumbnail.

## 2026-11-08 - Tar archives with any name
### Fixed
- A tar archive packed as .xz, .gz or .bz2 whose name does not end in ".tar" (for example "backup_tar.xz") now opens as an archive with its files listed, instead of showing one unnamed file.

## 2026-11-08 - Swipe hint and lift removed
### Removed
- The first-run hint that told you to swipe a row right to share it or left to delete it. Rows cannot be swiped; use the long-press menu or the selection bar.
- The small lift (scale-up) of a file or folder while you hold it. Long-press still starts selection with a tick.

## 2026-11-08 - Wide screens
### Added
- On a wide window (tablet, unfolded foldable) with split screen off, the side menu stays open next to your files and the menu button is gone.
### Changed
- Lists get wider side margins on bigger screens, and bottom sheets float in the middle from 600 dp up.

## 2026-11-07 - Finished jobs say so
### Changed
- When a copy, zip or similar job finishes while a viewer is open, the progress bubble pulses and the check mark pops. The bubble stays 4 seconds, then fades away. Off with "Reduce motion".

## 2026-11-07 - Back gesture preview
### Changed
- On Android 13 and newer, the back gesture now shows the system preview animation on the search, inbox and print screens. In search with files selected, Back still clears the selection first.

## 2026-11-07 - Folders in search look like folders
### Changed
- Folders in the search results now use the same folder picture as the file list.

## 2026-11-07 - Smoother folder changes and selection bar
### Changed
- Opening a folder or going up: the old list now moves a little and dims behind the new one.
- The selection bar at the bottom slides down and fades when you clear the selection, instead of vanishing. Off with "Reduce motion".

## 2026-11-07 - Pictures and videos shrink back
### Changed
- Closing a picture or video you opened from the file list now shrinks it back into its thumbnail. If you swiped to another picture first, it fades away as before. Off when "Reduce motion" is on.

## 2026-11-07 - Pull to refresh feels right
### Changed
- Pulling the file list down gives a light tick exactly when the pull is far enough to refresh, instead of when the refresh starts.

## 2026-11-07 - Viewer bars that fade
### Changed
- The top bar of the picture, video and PDF viewers now fades away after 3 seconds and fades back when you tap, instead of cutting. It stays plain when "Reduce motion" is on and never hides with a screen reader.
- The video header hides after 3 seconds like the other viewers (it was 3.5).
- The top row of the search screen has the same soft glass tint as the other bars.

## 2026-11-07 - Calmer text sizes and smoother closing
### Changed
- Text across the native screens (storage analyzer, print log, text editor, PDF / image / video viewers, file list, inbox, search) now uses one common set of sizes, so similar texts look the same everywhere. Some texts are one point bigger.
- Closing a picture, video or PDF fades and shrinks it away instead of cutting. The PDF reader fades in when it opens. Both are off when "Reduce motion" is on.
- The pull-to-refresh circle has the same soft glass tint as the bars.

## 2026-11-07 - Clearer dialogs
### Changed
- More questions and notices now start with a coloured icon (info, warning or danger): empty the Recycle bin, exit, import / restore settings, merge albums, find duplicates, print anyway, and the details / comments / notes / text-reading windows.
- "Empty the Recycle bin?" in the menu now has the red delete style, like the other one.

## 2026-11-07 - Orange colour, folder colour and button shape
### Changed
- The orange of the light theme is a little stronger and more readable (buttons, selected items, links).
- Folders now take the colour of your theme (also in the Lite app); a folder you coloured yourself keeps its colour.
- The "New folder" button in the file list is a pill, the same as on the other screens.
- Print log, text editor, storage analyzer, PDF night button and the selection bar of the search screen follow your theme colours instead of fixed ones.
- Notes without a colour in the text editor use the theme background.

## 2026-11-07 - Big title on the file list
### Added
- The folder list now also opens with the big title, and it shrinks into the top bar as you scroll the list.
### Changed
- Wider screens (tablet, unfolded) get wider side margins on the title, notices and empty screens.

## 2026-11-07 - Big titles, pull circle, tabs and hints
### Added
- Screens drawn by the page (gallery and similar) now open with a big title that shrinks into the top bar as you scroll.
- Pull to refresh is now a small glass circle with a ring that fills as you pull, then spins while refreshing.
- The tabs in the print sheet have a coloured line that slides to the chosen tab.
- Long-press an icon button to see its name. The first time you see your files, a hint explains the row swipes (share right, delete left).
### Changed
- Progress bars on copy / move cards use the theme gradient and turn green when finished.
- Several notices at once collapse into one "N notices" row you can open.
- The recycle bin and settings search use the new friendly empty screen.

## 2026-11-07 - Friendlier empty and error screens
### Added
- Empty folders, "no matches" and "can't reach this device" now show a big icon with a soft glow, a short title, one line of help and a Try again button.
### Changed
- The notice bar under the top bar now has an icon, a coloured background (red, amber or blue) and an optional action button.

## 2026-11-07 - Dialog looks and theme colours
### Changed
- Delete, clear, error and info questions now show their coloured icon tile everywhere.
- The Details dialogs for files and text notes show a neat list of rows (path, size, date, encoding).
- The picture editor percentage and labels follow the theme colour; the text editor colour picker ring and search highlights follow the theme.

## 2026-11-08 - Top bar no longer garbled while scrolling
### Fixed
- While you scroll a folder, the title and icons on the top bar no longer look doubled or smeared.

## 2026-11-08 - Dialog types: info, warning, permission, success
### Added
- Dialogs can now show a coloured icon tile for information (blue), warning (amber), permission (theme colour) and success (green), with a small details list and an "Apply to all" switch.
- The "already exists" and "Replace layout" questions use the warning look and show the name and folder; the root access question uses the lock icon.
### Fixed
- The icon at the top of the Delete question was squeezed to a tiny size; it is full size again.

## 2026-11-08 - Folder badges in dark themes
### Fixed
- The small type badge on folders in the grid now uses the theme's card colour, so its icon is visible in dark themes (it sat on a fixed white plate).

## 2026-11-08 - Readable "duplicate?" label
### Fixed
- The "duplicate?" label on files now uses the theme's warning text colour, so it stays readable on every theme.

## 2026-11-08 - Selected thumbnails shrink
### Changed
- In the grid, a selected picture thumbnail now shrinks a little so the selection colour shows around it.

## 2026-11-08 - Dock icons and thumbnail corners
### Changed
- The coloured icons in the bottom action bar now follow the theme and look right in dark themes too.
- Picture thumbnails in the grid have smaller corners when there are more columns.

## 2026-11-08 - Download cards follow the theme
### Changed
- The download progress cards now use your theme's card, text and accent colours instead of a fixed dark grey and orange, so they match light and dark themes.

## 2026-11-08 - Theme colours in the player and the new-file dot
### Fixed
- The video player's progress bar now uses the colour of your theme instead of a fixed blue.
- The red dot on files that are less than a minute old now follows the theme's error colour.

## 2026-11-08 - Swipe rows, folder slide
### Added
- In the file list, swipe a row right to share it or left to delete it (the usual Delete question still appears).
- Deleted files now fade out and the rows below slide up.
- Opening a folder slides the list in from the right; going up slides it in from the left.

## 2026-11-08 - Theme picker colours
### Fixed
- The Light, Dark and Follow system chips in the theme picker now show the real colours of those themes.

## 2026-11-07 - Frosted bars and a smoother picture opening
### Added
- On Android 12 and newer the top bar, the action buttons at the bottom and the side menu now blur the files behind them (Glass quality Full or Auto; Light and Reduce transparency keep them solid).
### Changed
- Opening a picture or video from the list or grid now grows it straight out of its thumbnail, and the buttons fade in a moment later.

## 2026-11-07 - Ripples everywhere and a heading pill
### Added
- Gallery thumbnails and side menu rows now show the same soft ripple when touched.
- While you scroll a long folder, a small pill at the top names the group you are in (letter, size or month).
### Changed
- The action buttons at the bottom now appear one after the other.
- The month and day headings in the gallery open their selection circle with a short squeeze.

## 2026-11-07 - Smoother lists
### Added
- Touching a file or folder in the list or grid now shows a soft ripple.
- A loading skeleton appears while a folder opens slowly.
### Changed
- Fixed the garbled top bar: the title and icons were drawn twice at the top of the list.
- Selecting a file flips its icon into the check mark.
- Long-pressing a file lifts it slightly.

## 2026-11-07 - Colours and tiles
### Changed
- Files without a picture in the grid view now show the same coloured type tile as the list.
- The top bar is see-through while the list is at its top and fills in as you scroll (when glass is on).
- Storage analyzer colours and code colours in the text editor follow the theme.
- Devices, FTP and cloud screens use coloured icon tiles.
### Fixed
- The Themes tab in Settings no longer freezes the app, and its buttons work again.
- The theme preview card shows real contrast numbers instead of NaN.

## 2026-11-07 - Storage card in the side menu, glass bars
### Added
- The side menu starts with a storage card: a ring and the free space of this phone. Tap it to open the storage analyzer.
### Changed
- The top bar, the bottom action bar and the side menu follow the Glass quality setting; at the lowest step they are flat and solid.
- The New folder button, progress bars and message pills use soft gradients, and shadows take a tint of the theme colour.
- In the Windows 11 theme the rounded corners now also apply to the bottom bar buttons, the message pill and the View options sheet.
### Fixed
- The More menu of the selection bar closes when you tap outside it (it used to get stuck).

## 2026-11-07 - Smoother sheets, snackbars and screen reader support
### Added
- View options sheet: glass look, drag handle, and swipe down to close.
- Undo messages show a small countdown bar.
- Screen reader (TalkBack) now reads file names, folder / file, selection state, gallery cells and side menu entries.
### Changed
- Messages appear above the bottom action bar instead of covering it, and fade out smoothly.
- Repeated messages like "3 files" then "4 files" update in place.
- Dialogs and sheets close with a short animation.
- Filter chips are easier to tap and show a press ripple.

## 2026-11-07 - Light / Dark mode, theme preview, contrast
### Added
- Settings > Theme: choose Auto, Light or Dark and each theme switches to its partner (Sky and Ocean, Mint and Forest, Windows 11 Light and Dark and more).
- A live preview card in the theme picker shows how a theme will look and its text contrast.
- The Custom theme can follow the system Light / Dark setting.
- A switch to turn off the Windows / Ubuntu look of the font.
### Changed
- High contrast themes have a thicker focus ring and flat backgrounds.
- Buttons in the Windows 11 and Ubuntu themes use the theme colours.
- A few orange, blue and purple theme colours are slightly adjusted so button text is easier to read.

## 2026-11-07 - More button fix
### Fixed
- The More button in the action bar now opens its menu.

## 2026-11-07 - Swipe actions, fast scroller, softer motion
### Added
- Swipe a file row right to share it or left to delete it.
- Long lists get a fast scroller with a letter or date bubble.
- Opening a folder slides the list in; deleted items collapse away.
- The start menu background drifts slowly (off in battery saver and with reduced motion).
- Text fields in sheets get a floating label and a clear button; password fields get a show / hide button.
### Changed
- Glass quality in Settings is now a sliding segmented control.
- The top bar turns into frosted glass once you scroll.
- A pressed-and-held file lifts slightly while its menu is open.

## 2026-11-07 - Smoother closing, swipe sheets down, Undo timer
### Added
- Dialogs, sheets and menus now fade out when they close instead of vanishing.
- Bottom sheets can be dragged down to close.
- Messages with an Undo button show a small timer bar that runs out.
### Changed
- Repeated messages like "3 files" then "4 files" update the same message quietly.
- Screen readers announce the selection count in the gallery.
- Office files in the grid have the same coloured tile as other file types.

## 2026-11-07 - Screen reader for the top bar and action bar, nicer fields
### Added
- Screen readers (TalkBack) now read and press the buttons of the top bar, the action bar, the add button and the progress card.
- Text fields in dialogs have a floating label and a clear (x) button.
- Moving slider shows its value in a small bubble.
- Android 12 and newer: the start screen uses the app colours.
### Changed
- The search box is a taller pill.
- Chips can be tapped a little above and below as well.

## 2026-11-07 - Floating action bar and drawer
### Added
- The bar with Copy, Cut, Delete and the other file actions now floats above the list as a rounded glass card and slides up when you select something.
- When more than 5 actions apply, the middle ones move into a "More" menu; Delete always stays on the bar.
- Buttons in the top bar and the action bar show a ripple when you touch them.
### Changed
- The side menu is rounder: wider panel, rounded corners, pill-shaped selected row, lighter section titles.
- The "N selected" bar slides in over the top bar.

## 2026-11-07 - File type colours
### Changed
- Files in the list now show a coloured tile with a simple icon: pink for pictures, violet for videos, blue for music and documents, green for sheets, orange-red for slides, red for PDF, amber for archives, teal for code and text, lime for apps, grey for everything else. In big lists the file type is written under the icon.
- Main menu: tile colours follow the same file type colours in every theme (Graphite and True black stay grey).

## 2026-11-07 - New folder and main menu icons
### Changed
- New app icon mark: a white L with signal arcs on an orange background (Lite: light purple). The notification icon matches.
- Folders: new two-layer folder (darker back with a tab, lighter front with a soft shine) in lists, grids and the folder style preview. Folders use the app icon colour (orange, Lite: light purple) unless you gave them a style colour.
- Main menu: tiles are now soft two-tone colour tiles with a white or dark icon (whichever reads better), a light rim and a glow while pressed; the storage and devices cards use the theme gradient.
- Main menu: bigger menu and settings buttons.
- The "already exists" dialog (extract, copy, move) now shows only the file names and the choices, without the long explanation and question.

## 2026-11-07 - PC screen: Jobs tab and Delete logs
### Added
- PC screen: a Jobs tab (printing now, waiting, recent) and a Delete logs button that empties the print log on the PC (needs the new pcprint.py).

## 2026-11-07 - Bigger main menu
### Changed
- Main menu: bigger icons, tiles, top buttons and text, and buttons are at least 48 px high.

## 2026-11-07 - Easier to use with a screen reader and a keyboard
### Added
- A clear focus outline on every button and control when you use a keyboard (thicker with high contrast).
- Screen readers now announce dialogs, messages, progress and how many items are selected, and every icon button has a name.
- Escape closes the open dialog or panel; Tab stays inside a dialog.
### Changed
- Frosted bars turn solid while you scroll, so scrolling stays smooth.
- Long dialogs scroll when the text size is large.

## 2026-11-07 - Custom theme and a tidier theme list
### Added
- Settings, Appearance, Theme: a Custom theme. Pick a colour (0-360), how strong the tint is, Light / Dark / AMOLED, and the soft background glow on or off. The colours are made for you and kept readable.
- The theme list is grouped: Basic, Lumen, Contrast, Classic, OS flavours, Custom.
### Changed
- Every theme now has its own second and third accent colours, so the start menu glow, frosted glass, the dim behind dialogs and the focus ring follow the theme instead of always being orange.
- Windows 11 themes use the rounder Windows corners.
### Fixed
- Text on the main button in Ubuntu Aubergine, Peach and Garuda, and secondary text in Solarized Light, was a little too faint; now easier to read.

## 2026-11-07 - Calmer motion, glass fallback and loading placeholders
### Added
- Settings, Appearance: Glass quality (Auto / Full / Light), Reduce transparency, Reduce motion and Haptic feedback.
- Grey placeholder shapes with a soft shimmer while pictures and albums load, instead of a plain "Loading" text.
### Changed
- Frosted glass steps down by itself on slow phones and in battery saver; with Reduce transparency every surface is solid.
- Dialogs, bottom sheets, menus and messages open with one set of timings; with Reduce motion they only fade in.
- Pictures and videos grow out of the thumbnail you tapped.
- Vibration is more consistent: stronger for errors and destructive confirmations, light for selecting and switches.
- Changing the theme fades the colours instead of jumping.

## 2026-11-07 - Glass and soft background
### Added
- The start menu has a soft coloured background glow behind the tiles (off in the pure black theme).
### Changed
- Dialogs, bottom sheets, pop-up menus and messages are now frosted glass: the page behind shows through blurred, with a light rim and a tinted shadow.

## 2026-11-07 - Colour depth and shadows
### Changed
- Main buttons, the round add button, switches, tick boxes, selection circles and progress bars get a soft two-tone colour instead of a flat fill.
- File icon tiles in page lists fade from a lighter to a deeper shade of their colour.
- Menus, messages, dialogs and sheets cast softer, theme-tinted shadows; dark themes lean on shadow strength instead of colour.
- The main button in native dialogs has the same soft colour fade.

## 2026-11-07 - Lists and touch feedback
### Changed
- A soft ripple spreads from your finger on buttons, chips and option rows.
- Selected rows are a little tighter to the edges with softer corners.
- Rows are separated by a thin line that starts at the text, not at the screen edge.
- Date headings in the gallery have more space above them and a calmer look.

## 2026-11-07 - Buttons, chips, switches and text fields
### Changed
- Buttons are round with one size set: main (filled), tonal, outline, text and red filled Delete; dialog buttons are taller and easier to hit.
- Chips are rounded pills; selected chips are tinted and can show a check mark.
- Switches have a check mark in the thumb and the thumb grows while pressed; check boxes and radio buttons follow the theme colour.
- Text fields have a soft filled look with a line that turns to the theme colour while typing.
- The text size slider in Settings shows its filled part in the theme colour.

## 2026-11-07 - Icons: files, folders and app icon
### Changed
- File type icons, folder symbols (heart, home, work, lock ...) and the remaining menu icons now use the same rounded outline style.
- New app icon: two stacked rounded squares with an L on an orange gradient, with a one-colour version for themed icons and a matching notification icon.
- The Lite app icon is now a brown sibling of the main icon.

## 2026-11-07 - New icon style
### Changed
- Toolbar, menu and action icons (back, close, search, copy, share, delete, print, settings, view modes and more) are redrawn as one rounded outline set.
- The start menu tiles for Downloads, Printers, FTP, Cloud, Devices, Storage and Shell use the same outline icons.

## 2026-11-07 - New look for messages and dialogs
### Changed
- Short messages (Copied, Saved, errors) now appear as a rounded pill that matches the theme; failures get a red cross and stay longer.
- All dialogs share one look: rounder corners, filled OK button, red Delete button with a bin icon, long button labels stacked full width.

## 2026-11-07 - Day view in the Gallery
### Added
- Gallery albums now group pictures by day like Google Photos (Today, Yesterday, weekday, then date). Tap a day heading to select that whole day.
- Size and sort sheet has a new Group by date choice: Day or Month.

## 2026-11-06 - Undo countdown only for permanent delete
### Changed
- After "Delete permanently" a 5 second Restore countdown appears; tap it to bring the files back to where they were, otherwise they are deleted for good when it ends.
- "Move to bin" no longer shows the countdown (the files stay in the Recycle bin for 30 days).

## 2026-11-06 - Change log always visible
### Changed
- Settings > Check for updates now shows the change log even when no update is available (with only a Close button).
- The update window lists the change log of every version, newest on top; the newest version is shown in a green tinted card and the installed version is marked.

## 2026-11-05 - Recycle bin: order, days left, search
### Changed
- The Recycle bin lists the newest deleted items first and shows how many days each one has left before it is removed automatically.
### Fixed
- Searching in the Recycle bin finds deleted items and the files inside deleted folders by their normal names.

## 2026-11-05 - Recycle bin opens as a folder

### Changed
- The Recycle bin now opens like a normal folder: enter deleted folders, see icons and thumbnails, open files.
- Select items in the bin to Restore, Copy or Delete forever; the Empty bin button is at the bottom right.

## 2026-11-04 - PDF page cache settings and care
### Added
- New Settings page "PDF page cache": choose from which size PDFs are prepared (or all PDFs), the picture quality and a size limit, see the used space and clear all caches
- A PDF page preparation that was running when the app was closed by the system continues by itself the next time the app starts
### Changed
- Renaming or moving a PDF now keeps its prepared pages; deleting a PDF also deletes its prepared pages
- When the size limit is reached the oldest prepared PDFs are removed first, also those stored next to the PDF

## 2026-11-04 - Safer PDF page preparation
### Changed
- Preparing the pages of a big PDF now runs in a separate background process: if the PDF engine runs out of memory or crashes, the app stays open and the preparation continues by itself
- A page that keeps crashing the engine is skipped and shown as "could not be drawn" instead of stopping the whole PDF

## 2026-11-04 - New fast viewer for big PDFs
### Changed
- Big PDFs (10 MB or more) now open in a new viewer that shows the prepared page pictures straight away: smooth scrolling, pinch and double-tap zoom, no white pages
- Pages still being prepared show a grey tile with the page number instead of a blank page
- A page that could not be drawn says so; tap it to try again
- The page overview uses the saved small previews, so it fills at once

## 2026-11-04 - Smaller, faster PDF page pictures
### Changed
- Prepared pictures of big PDF pages are now smaller (WebP) and sharper up to 1.5x zoom, so they load faster and take less space
- Page sizes are saved first and pages next to the one you are reading are prepared first
- Big PDFs prepared before this update are prepared again once
### Added
- Small page previews are prepared together with the pages

## 2026-11-04 - PDF pages no longer turn white
### Fixed
- Pages of big PDFs no longer stay white: when a page cannot be drawn sharp (zooming, heavy pages) the prepared picture is shown instead of a white page, and a good page is never replaced by a white one
- Preparing the pages in the background no longer draws at the same time as the reader, which was a cause of white pages and missing pictures
- A page that comes out white while preparing is retried several times before it is given up
### Changed
- The PDF viewer now always shows the prepared picture first, also when zoomed (enlarged at once, then redrawn sharp in the background)

## 2026-11-04 - Cached PDFs show before they load
### Changed
- A big PDF whose pages are already prepared now shows all its pages at once, without waiting for the file to be opened (the file opens quietly in the background for zooming and printing)
- While you read, preparing the pages of another big PDF is slower so it does not get in your way

## 2026-11-04 - Big PDFs open instantly
### Added
- Big PDFs (10 MB or more) are now prepared once: every page is saved as a picture in a "cache" folder next to the PDF, named after it, so the next time all pages show at once
- The preparing goes on in the background with progress in the notification, even after you close the app or the screen turns off, and carries on from where it stopped the next time you open the PDF
### Changed
- PDFs on this phone are opened directly from their folder instead of being copied first
- PDFs from other devices or SMB keep their prepared pages inside the app, up to 2 GB in total

## 2026-11-04 - Live print screen
### Added
- A new screen in the app shows the same live print window as the PC: received, preparing pages, sending, printing, finished, with page count, printer problems and the live log
- It opens by itself when you print to a PC (can be turned off on the screen) and from the new Job tab in the PC screen

## 2026-11-02 - Update downloads the right edition
### Fixed
- Check for updates in the normal LANShare app can no longer hand you the Lite APK: a new version is offered only when its own APK is ready, and the app never opens the release page instead
- A new release now appears only after both the normal and the Lite APK are attached

## 2026-10-31 - Remote shell: Upload & run, no time limits
### Added
- Remote shell: a third choice, Upload & run. Pick a .py, .bat or .exe file (or several) on the phone: it is sent to the PC and started there in its own window, exactly as if you had double-clicked it. Its text shows on the phone live and you can type into it (update Phone Explorer on the PC)
- Upload & run: a list of the programs started from the phone, with Open (come back to one that still runs) and Stop
- Upload & run: optional arguments for the program
### Changed
- No more time limits: a shell or a program stays on the PC until you close or stop it (before, the PC closed a shell after 5 minutes without contact, and the phone gave up after 10 minutes without a network or 150 seconds for typed keys). A 4th shell closes the one that was used least recently
- Leaving the Upload & run screen, or closing the app, does not stop the program any more; use Stop

## 2026-10-31 - Remote shell: screen no longer garbled
### Fixed
- Remote shell: long output (for example a pasted block of code) could be drawn over itself, with pieces of other lines mixed in, after the keyboard opened or closed. The PC now always gets the real screen size, and keeps asking while the network is away (update Phone Explorer on the PC)
- Remote shell: if Windows refuses a screen-size change, the phone now notices and tries again later instead of staying out of step (update Phone Explorer on the PC)
- Phone Explorer on the PC: the list of wrong-password attempts no longer grows without limit, and the program can be loaded without the window part (for tests)
### Removed
- An old, unused command route inside the app (nothing changes on screen)

## 2026-10-31 - Remote shell ends when you leave
### Added
- Remote shell: tapping the tile now first asks cmd or PowerShell, then shows the PCs found and the password (filled in from last time). It no longer connects by itself
- Remote shell: a Paste key in the key row pastes the clipboard straight into the shell, in one tap, with no extra box or question (also for many lines of code)
### Changed
- Remote shell: going back from the screen, or closing the app, now ends the shell on the PC (and anything it was running). Before, it stayed open for 30 minutes
- Remote shell: if the phone disappears without saying goodbye, the PC closes the shell after 5 minutes (update Phone Explorer on the PC)

## 2026-10-30 - Remote shell: no more doubled letters
### Fixed
- Remote shell: letters typed on the phone keyboard were sometimes sent twice; now once

## 2026-10-30 - Remote shell: PC side fix
### Fixed
- Remote shell: the PC program now starts the shell in the way Windows expects, so the terminal screen is no longer blank (update Phone Explorer on the PC)

## 2026-10-30 - Remote shell: typing on the phone keyboard
### Fixed
- Remote shell: letters typed on the phone keyboard (with word suggestions) now reach the PC; before, they could be lost
- Typing while no shell is open now says so instead of doing nothing

## 2026-10-30 - Remote shell: keyboard comes back
### Fixed
- Remote shell: tapping the terminal now brings the keyboard back even after it was hidden with the Back button
### Added
- New ⌨ key at the start of the key row: tap it to show the keyboard

## 2026-10-30 - Remote shell: zoom, find, colours, save (part 5)
### Added
- Pinch with two fingers to make the terminal text bigger or smaller (also A− / A+ in the ⋮ menu); the size is remembered
- ⋮ menu: Find (searches the whole scroll-back, ▲ ▼ to jump, Turkish i / İ / ı match each other), Colours (Campbell, Classic black, PowerShell blue), Save screen as a file, Share screen text
- Scroll-back is now about 10,000 lines (was 5,000)
- When you connect you choose cmd or PowerShell on the same sheet

## 2026-10-30 - Remote shell survives network changes (part 4)
### Changed
- If Wi-Fi or Tailscale changes, or the phone sleeps, the shell reconnects by itself and keeps retrying for 10 minutes; the title shows "reconnecting…" meanwhile. Turning the screen on or getting the network back reconnects at once
- Keys you type while the connection is away wait and are sent when it is back (up to 2.5 minutes), each exactly once
- Close the app and open it again: Remote shell comes back to the same shell on the PC with its output (the PC keeps it for 30 minutes without the phone)
- Big output such as `dir C:\ /s` no longer freezes the phone: the screen is fed at the speed it can draw
- Needs the updated PC program for the shell to be found again with the right key counter (an older one still works)

## 2026-10-30 - Remote shell: full key row (part 3)
### Added
- The key row under the terminal now has Esc, Tab, Ctrl, Alt, the four arrows, Home, End, PgUp, PgDn, and the symbols | \ ~ /, plus ^C, Backspace and Del
- Ctrl and Alt stay pressed for the next key only: tap Ctrl, then C (on the phone keyboard or in the row); Ctrl or Alt with an arrow, Home, End or PgUp / PgDn also works
- Arrows, PgUp, PgDn, Backspace and Del repeat while you hold them
- A real keyboard connected to the phone keeps its shortcuts; Turkish letters (ç ğ ı ö ş ü) type and show correctly

## 2026-10-30 - Remote shell: select, copy, paste (part 2)
### Added
- Long-press the terminal to select a word, then drag the two round handles (or drag over the text) to select more; a small menu shows Copy, Paste, Select all, Clear and Done
- Paste puts your clipboard into the PC shell; pasting several lines asks first because every line runs at once. If Android blocks reading the clipboard, a box opens where you long-press and paste
- Ctrl+C (the ^C key or a real keyboard) copies when text is selected, otherwise it stops the running command
- New Backspace and Del keys in the key row; hold them to repeat
- Clear wipes what the phone shows; the PC shell is not touched

## 2026-10-30 - Remote shell is a real terminal (part 1)
### Changed
- Remote shell now shows the real cmd (or PowerShell) of your PC on a full black terminal screen: type right after the prompt, `cd` stays, Backspace, Tab and arrow keys work, and programs like `python` or `ping -t` run as on the PC
- A small key row (Esc, Tab, Ctrl, arrows, ^C) sits under the terminal; the cmd / PS button in the top bar switches the shell
- If you leave the screen, the shell stays open on the PC and you come back to it
- Needs the new PC program (Phone Explorer, Windows 10 version 1809 or newer)

## 2026-10-30 - Permanent delete and quick Undo
### Added
- The delete dialog now has a red "Delete permanently" button next to "Move to bin" (this phone's files and the gallery); it skips the Recycle bin
- After a delete to the Recycle bin, a small round Undo button appears for 5 seconds with the countdown in the middle; tap it to put the items back

## 2026-10-30 - Quick corruption check for archives
### Added
- When you open an archive, the app now runs a quick check and shows "Checked" (all fine), "May be damaged" or "Damaged" next to the archive size; tap Details for the reason
- A warning pops up (once per archive) when damage is found, with a Details button
- ZIP files: the file list and a sample of files inside are tested without unpacking anything, so it stays instant even for big archives
- 7z, TAR.GZ, TAR.BZ2, TAR.XZ and RAR files: the start (and the end of XZ files) is tested for a valid header

## 2026-10-30 - Remote shell shows output live
### Changed
- Remote shell now shows a command's output line by line while it runs (needs the updated Phone Explorer program on the PC; an older one still shows everything at the end)

## 2026-10-30 - Remote shell keeps working on Tailscale
### Fixed
- No more "connection abort" in the Remote shell over Tailscale or when Wi-Fi changes: the phone now keeps asking for the answer and reconnects by itself
- Commands can run up to 30 minutes (disk checks, long copies) and their answer is no longer lost
- Turkish and other special characters in command output show correctly
- Commands that wait for a key press (pause, chkdsk questions) no longer hang forever
- The PC program opens the Windows firewall for Tailscale and the home network by itself

## 2026-10-30 - Remote command on PC
### Added
- New "Remote shell" tile on the Main menu (and in the side menu): a full-screen terminal for your PC with a command box, a PowerShell switch, command history and a Clear button. Pick the PC (found on Wi-Fi or Tailscale) or type its address, enter the password you set on the PC once, and tick "Remember password" so it never asks again
- On the PC, the Phone Explorer window has a password box and one button that turns remote commands ON or OFF (off by default). Five wrong passwords lock the PC for a minute
- The PC program always runs as Administrator (one prompt; it closes if you decline) so commands have admin rights, and can start with Windows already elevated

### Changed
- Commands on the PC can now run up to 5 minutes (was 1 minute), so long jobs such as disk checks finish

### Removed
- Phone Explorer settings: the old Remote command button (it is now the Remote shell tile), the FTPS and Require FTPS switches, the certificate line, the Pairing QR code and the long hint text (the PC tool finds the phone by itself)


## 2026-10-29 - USB / OTG drives
### Added
- Memory sticks and disks on an OTG cable now show up in the device list like any other place: browse, copy, move, search, preview and open files on them
- Settings > USB / OTG drives: Show USB drives (on by default), Open drive when plugged in (off by default), Read-only (off by default, nothing on a drive can then be copied to, changed or deleted)
- Each drive shows its free space and has an Eject button that opens Android's storage screen
- The three new switches are part of Export / import settings

### Changed
- Files deleted on a USB drive are removed for good (the recycle bin only holds files from this phone)

## 2026-10-29 - Sidebar text size
### Added
- Settings now ends with an "Exit app" button that stops sharing and closes the app
- Deleting from Universal search now shows what is happening: a progress bar, the item being moved (name, folder, size, date), counts, megabytes, time and time left, a Cancel button, and a list of what failed and why
- Emptying the recycle bin (Free up space) now shows a progress bar, items and megabytes freed, the item being deleted, the time taken and time left, and a Cancel button
- Logs now also show Office previews: when a Word, Excel or PowerPoint file is opened, whether exact pages or the simple view was used, how long it took, and why it failed

### Fixed
- LANShare Lite now says "LANShare Lite" in its notifications and printer names
- LANShare Lite's icon (app list and notification list) now has a light purple background so it is easy to tell from LANShare
- The Logs screen now uses the app font like the rest of the app
- Notifications now always use the app's own colour (orange for LANShare, purple for Lite)
- The sidebar text now follows Settings -> Text size exactly like the rest of the app (it was scaled twice and looked too big)

## 2026-10-29 - Purple lite notifications

### Changed
- The Lite edition's notifications now use the purple colour too, so they are easy to tell apart from the normal app's orange ones.

## 2026-10-29 - Purple lite icon

### Changed
- The Lite edition now has a purple app icon, so it is easy to tell apart from the normal orange one on the home screen.

## 2026-10-29 - Smaller lite edition

### Removed
- Lite edition only: Image search and the PaddleOCR text model are left out to make the APK about 7 MB smaller (text recognition in pictures and PDFs still works through the Google ML Kit reader). Use the normal APK if you want them.
- Lite is now a separate app ("LANShare Lite"): it installs next to the normal one instead of replacing it. Settings are not shared between the two; run only one at a time.

## 2026-10-29 - Lite edition

### Added
- Every release now comes as two APKs: the normal app and a smaller "lite" one. Lite leaves out the bundled Word / Excel look-alike fonts and the extra app fonts (the default font stays). Everything else works the same; Office files may show in the phone's own fonts.

### Changed
- Settings > Check for updates downloads the same edition you have installed (lite stays lite).

## 2026-10-29 - Print button only for printable files

### Fixed
- The Print button in the selection bar now appears only when every selected file can be printed (before, one printable file was enough, even with a zip selected).
- Same rule for Extract (only when everything selected is an archive), To Print space (only pictures / PDFs) and Duplicates (only folders): the button no longer shows when part of the selection would be ignored.

## 2026-10-29 - Archive details

### Added
- Inside a ZIP, RAR, 7z or TAR file, a new strip under the path bar shows the type, archive size, number of files, how much space the compression saves, and whether a password is needed. Tap the strip for the full details: unpacked size, folders, largest file, oldest and newest file dates, compression methods, password type (for example AES-256 or the weak ZipCrypto), comment and more.

## 2026-10-28 - Rounder corners

### Changed
- Photo, video and Print space grids: the picture tiles now have rounded corners, like the album covers.
- File list: the highlight of a selected or pressed row is now rounded, like the grid cells.

## 2026-10-28 - Print button in the text viewer

### Added
- Text files: a Print button at the top of the viewer opens the same printer picker as the file list. Unsaved changes are saved first.

## 2026-10-28 - Print space: layout for the selected pictures only

### Added
- Print space: select pictures and tap Layout. The layout editor then shows, arranges and prints only those pictures, not everything held in Print space. The Layout button at the top still opens all of them.

## 2026-10-28 - Photo albums show only photos

### Fixed
- Opening an album in the Photos gallery no longer shows the videos in that folder. Videos are in the Videos gallery.

## 2026-10-28 - Export / import settings in Settings

### Fixed
- Settings has the Export / import settings item again: save your settings to a file, or load them from one. Passwords and the Phone Explorer PIN are only included if you tick the box.

## 2026-10-28 - Logs in plain words

### Changed
- The log screen is now called Logs and opens in a Simple view: short plain sentences ("Printing finished", "The printer has a problem"), a count of problems at the top, and a "What to try" tip under each problem. Technical view (tap the top button) keeps all the old details.
- The Logs screen now fetches the PC log by itself when it opens and shows it first ("PC log"), followed by the phone's own log. Refresh also refreshes the PC part.
- PC screen: the Switch button is gone. A new Live | Logs tab row sits under the title; Logs opens the Logs screen for that PC.

## 2026-10-28 - Print queue works again

### Fixed
- Print queue: the screen now lists the jobs waiting on the PC and Cancel works. Copy the new pcprint.py (version 32) to the PC and run it once.

## 2026-10-28 - Print log screen reachable

### Added
- Settings > Print log opens the print log: readable lines, Full detail switch, Fetch PC log, Share, Copy, Open folder, Clear.
- The PC screen has a Log button that opens the print log with that PC ready for Fetch PC log.

## 2026-10-28 - Faster Office previews

### Changed
- Word, Excel and PowerPoint previews on the PC are much quicker: the PC keeps these apps ready in the background (hidden) instead of starting them for every file.
- Opening the same document again shows its preview straight away.

## 2026-10-28 - Print space: tap opens, hold selects

### Changed
- Print space: tap a picture to open it (swipe through the held pictures); press and hold to start selecting. While selecting, tap ticks or unticks.

## 2026-10-28 - Select several recent prints

### Added
- Print space > Recent prints: new Select button. Tick several prints (or All) and remove them in one go.

## 2026-10-28 - Two on the front, one on the back

### Added
- Print space > Layout > Auto-fill: new "2 on front + 1 on back" choice (the number follows Pictures per sheet). Each sheet gets the grid on the front and one picture on the whole back. Works in Grid and Free placement, Preview and Print.

## 2026-10-28 - Settings backup to Google Drive

### Added
- Google Drive screen: Back up settings saves your settings to My Drive (LANShare-settings.json), and Restore settings brings them back. Passwords and the Phone Explorer PIN are not uploaded.

### Fixed
- Add Google account now always asks which account to use, instead of signing in with the previous one.

## 2026-10-28 - FTP and Cloud servers on the Main menu

### Added
- Main menu: two new icons, FTP servers and Cloud servers. Tap one to see your saved servers or accounts and open them; the last row adds or edits them.

### Removed
- Main menu: the Printers and Favorite folders icons (Printers and Quick folders are still in the side menu).
- FTP servers and Google Drive accounts no longer appear in the Devices list (Main menu, side menu, device picker). The side menu's FTP button and Google Drive row are gone too.

### Changed
- Swiping left or right between devices skips FTP servers and Google Drive accounts.

## 2026-10-28 - Build fix

### Fixed
- The app builds again (print log and settings export/import code was missing a few pieces).

## 2026-10-28 - Google Drive: shared files and Trash

### Added
- At the top of your Google Drive: "Shared with me", "Shared drives" and "Trash". Open, download and copy shared files; upload into shared drives; search also looks in shared places.
- Move an item out of "Trash" to restore it.

## 2026-10-28 - Google Drive: faster big folders

### Changed
- Google Drive folders open at once from the last visit and update themselves in the background. Big folders load faster, and Drive's "too many requests" limit no longer stops thumbnails or copies.

## 2026-10-28 - Google Drive: polish

### Changed
- Google Drive places show a cloud icon, open faster, and ask you to reconnect when Google sign-in has expired.

## 2026-10-28 - Google Drive: rename, move, delete

### Added
- In Google Drive you can now rename, move and delete files and folders. Deleted items go to Drive's trash, so you can get them back for 30 days.
- Copying inside the same Drive account is instant, and files copied to or from Drive keep their original date.

## 2026-10-28 - Google Drive: upload

### Added
- You can now copy files and folders from the phone or other places INTO Google Drive. Big files are sent in pieces and continue after a short network break. Copying a file that already exists in Drive adds a new version instead of a second copy.

## 2026-10-28 - Google Drive: browse and download

### Added
- Your Google Drive accounts now appear in the device list. Open one to browse My Drive, search by name, open files and copy files or folders from Drive to the phone or other places. Google Docs, Sheets and Slides come as Word, Excel and PowerPoint files. Putting files into Drive follows in the next versions.

## 2026-10-28 - Google Drive sign-in (first step)

## 2026-10-30 - Remote command for the PC tool

### Added
- The Phone Explorer PC tool can now run as Administrator and asks for that once when it starts.
- The PC tool has a new "Remote commands" PIN and an on/off switch to let the phone run commands on it.
- Phone Explorer settings now have a "Remote command" button to run a command on the PC and see the result (needs the PC switch above turned on, and the PC's own app update).

### Added
- Main menu > Google Drive: sign in with your Google account. You can add, reconnect and remove accounts. Browsing your Drive files follows in the next versions.

## 2026-10-27 - Build fix

### Fixed
- The app builds again (search index screen was missing a function).

## 2026-10-26 - Storage analyzer on other devices: Open

### Added
- Storage analyzer on another device (phone, SMB, FTP): touch and hold a file now offers "Open" first and "Open containing folder" second.

## 2026-10-26 - FTP tile removed from the main menu

### Removed
- The "FTP Servers" tile is gone from the main menu (FTP is still in the side menu, bottom row).

## 2026-10-26 - Storage analyzer: Open containing folder

### Fixed
- Storage analyzer: "Open containing folder" in the details window now really opens the folder (Folders tab, folder selected and shown), also when you came from the Files tab.

## 2026-10-26 - Test suite removed

### Removed
- All automatic component tests were removed from the project (the app itself is unchanged).

## 2026-10-26 - Search moved out of the menus

### Removed
- "Search everything" item removed from the side menu.
- "Search" tile removed from the main menu.

### Changed
- Universal Search is now opened only with the search button in the file manager (it searches the current folder; from the storage root it searches the whole storage).

### Added
- The update dialog now shows what was added, removed or changed (all versions you skipped, newest first) before you press download.

## 2026-11-07 - Lumen native interface consistency pass

### Changed
- Added an Activity-lifecycle Lumen pass for native screens: system status/navigation bars follow the active Lumen canvas and light/dark icon contrast; default monochrome text and editable fields use Lumen ink, muted ink and primary focus tint; standard buttons receive Lumen primary text and a 48 dp minimum touch height.
- The pass deliberately preserves explicitly coloured feature controls, custom artwork, viewer stages and non-default surfaces.

### Notes
- This is a shared native baseline, not a claim that every outstanding Lumen spec item is complete. Large collapsing/search/viewer bars, native tooltips, tab transitions, dedicated empty/error states, typography-scale migration and device/TalkBack verification remain open.
