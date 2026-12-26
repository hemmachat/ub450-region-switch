# DP-UB450 / UB150: Blu-ray region switch

Play Blu-ray discs from other regions on a DP-UB450, DP-UB150 or a similar
MediaTek-based player. You do not need to solder anything. DVD region changes
are included in Method 3, but they are not verified yet.

> **New in v1.20 (15 Dec 2026):** HDMV-only discs (no `BDMV/JAR`) can now be
> played. See [HDMV-only discs](#hdmv-only-discs-no-java).

## Quick start (Method 1)

Play discs from either region on a tested DP-UB450 or DP-UB150 with one USB
stick left in. Method 1 is the default in `make-usb.py` and works for most
discs that have Java menus (BD-J). It does not work for discs with no Java
menus (HDMV-only). Many boutique and smaller-label discs are HDMV-only, for
example discs from Kino Lorber, Vinegar Syndrome, Severin Films and Yellow
Veil Pictures. For those discs, use the [decision matrix](#decision-matrix)
to pick Method 2 (HDMV-only mode) or Method 3. Tested players are in
[Players and regions confirmed so far](#players-and-regions-confirmed-so-far-26-dec-2026).

**You need:** a DP-UB450 or DP-UB150, a FAT32 USB stick, a computer with
Python 3 and a terminal (Mac, Linux, or Windows with WSL), and a **warm-up
disc**. That is a Blu-ray with Java menus that the player can play now: an A+B
disc, or one from the player's own region. Chernobyl is one tested example.

1. **Update the firmware.** On the player: Setup → System → Firmware Update.
   The tested version is 1.27.
2. **Download this repository.** On the repository page click
   **Code → Download ZIP** and unzip it.
3. **Make the USB stick.** Plug in the stick. In the repository folder run
   `python3 make-usb.py`, press Return for Method 1, enter the USB drive path,
   and press Return for the region value (the default `1` is fine). Then eject
   the stick.
4. **First run.** Unplug the player at the wall, insert the stick into the
   player, and power on. If the USB media menu appears, press **Return**. Wait
   for the home screen, then 15 more seconds. Insert the warm-up disc and wait
   about 30 seconds. Unplug the player, then power on once more.
5. **Play.** Wait for the home screen, then 15 more seconds. Insert the
   warm-up disc. Wait for its menu, then 10 more seconds. Without powering
   off, eject it and insert the disc you want to watch.

Keep the stick in the player while watching. Start every power-on with a
warm-up disc.

Methods 1 and 2 store one setting on the player (the Blu-ray region byte, set
to `3`). The region the helper sets lasts until the player is turned off or
unplugged.
Method 3 changes the player's own region, so read its warning first.

If a disc still shows the region message, use
[Method 2](#method-2--per-disc-value). If you do not want a stick in the player
while watching, see
[Method 3](#method-3--region-switcher-no-stick-while-watching). The full
steps, file list and checks are in
[Method 1](#method-1--automatic-per-disc-region) below.

You can stop reading here if Method 1 works. The rest of this page covers the
other methods, details and troubleshooting.

## Contents

- [Quick start (Method 1)](#quick-start-method-1)
- [Which method should I use?](#which-method-should-i-use)
  - [Decision matrix](#decision-matrix)
  - [What the words mean](#what-the-words-mean)
  - [Players and regions confirmed so far](#players-and-regions-confirmed-so-far-26-dec-2026)
- [What you need](#what-you-need)
- [Common setup](#common-setup)
- [Make the USB automatically (optional)](#make-the-usb-automatically-optional)
- [Method 1 — automatic per-disc region](#method-1--automatic-per-disc-region)
- [Method 2 — per-disc value](#method-2--per-disc-value)
  - [HDMV-only discs (no Java)](#hdmv-only-discs-no-java)
- [Method 3 — region switcher](#method-3--region-switcher-no-stick-while-watching)
- [How to undo it](#how-to-undo-it)
- [FAQ](#faq)
- [Something not working? Send us these files](#something-not-working-send-us-these-files)
- [Help test US, UK and EU players](#help-test-us-uk-and-eu-players)
- [How it works](#how-it-works)
- [Building from source](#building-from-source)
- [Tests](#tests)
- [Sources and references](#sources-and-references)
- [Changelog](#changelog)
- [License](#license)

## Which method should I use?

**Watching boutique or smaller-label discs?** Many of their discs have no
Java menus (HDMV-only), so Method 1 cannot start on them. Examples include
discs from Kino Lorber, Vinegar Syndrome, Severin Films and Yellow Veil
Pictures. Use **Method 2, HDMV-only mode** (`acfg_region.txt`), or
**Method 3** if you do not want a stick in the player.

**Watching major-studio discs?** Start with Method 1. It handles most discs
with Java menus (BD-J).

### Decision matrix

Find the row that matches your discs or what you want. **Best** is the method
to try first.

| What you watch or want | Method 1: automatic | Method 2: per-disc value | Method 2: HDMV-only mode | Method 3: region switcher |
|---|---|---|---|---|
| Major-studio discs with Java menus (BD-J) from another region | **Best.** Reads each disc, no value to set | Works. One fixed value | Works. One region per session | Works. One stored region |
| Boutique and smaller-label discs (Kino Lorber, Vinegar Syndrome, Severin Films, Yellow Veil Pictures, Mondo Macabro, Scream Factory) | **No** on HDMV-only discs. BD-J discs only | **No** on HDMV-only discs. BD-J discs only | **Best.** Plays HDMV-only and BD-J discs. One region per session | Works. One stored region |
| A disc with no `BDMV/JAR` folder (HDMV-only) | **No.** The helper cannot start | **No.** BD-J discs only | **Best.** Insert a BD-J warm-up disc first | Works |
| A BD-J disc Method 1 does not play | **No** | **Best.** Set the value by hand | Works | Works |
| No USB stick in the player while watching | **No** | **No** | **No** | **Best.** Changes the player's stored region, so read the warning first |
| You do not want to change the player's own region setting | Yes | Yes | Yes | **No** |

HDMV-only mode uses `acfg_region.txt` on the stick. Copy
`usb-files/acfg_region.txt` to the stick root and set the region on line 1
(`1` = A, `2` = B, `4` = C). It uses the AU/UK 1.27 addresses, so other
models and versions are untested. The session is one region, so a disc from
the other region may be refused until you unplug the player or change the
value.

To check a disc, open it on a computer and look for a `BDMV/JAR` folder. See
[How do I check the disc has BD-J?](#how-do-i-check-the-disc-has-bd-j).

### What the words mean

- **BD-J:** the disc's menu is a small Java program. Most major-studio discs
  are BD-J. The helper can run on these discs.
- **HDMV-only:** a simpler menu with no Java. The helper cannot run on the disc
  itself.
- **Helper:** the small program on the USB stick (`BDJ.jar`) that runs when a
  disc's Java starts. It sets the player's region for the session.
- **PSR 20:** the player's Blu-ray region register. A disc's menu reads it to
  check the disc's region.
- **Warm-up disc:** the first disc after the player is powered on, whether
  with the remote or after unplugging it. It must be a BD-J disc the player can play
  without the helper: A+B, or a disc of the player's own region (locked is
  fine). The helper or script runs on it and sets the region. Wait for its
  menu, then eject it and insert the disc you want to watch. For an HDMV-only
  disc, insert the warm-up disc first and the HDMV disc second.
- **1, 2, 4:** the values used in the text files. 1 = A, 2 = B, 4 = C.

### 1. Major-studio discs: try Method 1 first

Method 1 reads each disc's own region check and sets the player to match. It
needs no per-disc value. Start with a warm-up disc (A+B, or one from the
player's own region). After that, most BD-J discs from either region play. If
your discs play, you are done.

### 2. If a disc still shows the region message

Open the disc on a computer and look for a folder called `BDMV/JAR`:

- **A `JAR` folder with `.jar` files**: the disc is **BD-J**. Use
  **Method 2 (per-disc value)**. Put `psr20_value.txt` on the stick with
  `1` (A), `2` (B) or `4` (C), and start with a warm-up disc.
- **No `JAR` folder**: the disc is **HDMV-only**. Use
  **Method 2 (HDMV-only mode)**. Put `acfg_region.txt` on the stick with the
  region. Insert a warm-up disc first, then the HDMV disc.

If you cannot check the disc and mostly watch major-studio discs, try Method 1
first. If `auto_region.txt` does not change when that disc starts, the disc is
probably HDMV-only. Then use the HDMV-only mode. If you mostly watch boutique
or smaller-label discs (for example, Kino Lorber or Vinegar Syndrome), start
with HDMV-only mode.

### 3. Only if you want no USB stick in the player

**Method 3** changes the player's stored region. It needs no stick while you
watch. Before you start, check that you have a warm-up disc that plays in the
region you are switching to. Without one, the player can stay stuck on that
region. Read the [Method 3 warning](#method-3--region-switcher-no-stick-while-watching)
first.

### Compare the methods

| Method | Best for | Pros | Cons |
|---|---|---|---|
| **1 — automatic** | BD-J discs from any region (most major-studio discs) | One stick, no per-disc value. The scanner reads each disc. Tested A, B and A+B. Menus keep working. | Only discs with Java (`BDMV/JAR`). Start with a warm-up disc after every power-on. Some region A discs still fail. The stick stays in the player. |
| **2 — per-disc value** | a BD-J disc the scanner does not recognise, or a fixed value | Predictable one value. Same jar. No scan needed. | Only discs with Java. A strict region B disc needs `2`, which then locks out region A. The stick stays in the player. |
| **2 — HDMV-only mode** (new in v1.20) | **HDMV-only** discs (no `BDMV/JAR`), common from boutique labels such as Kino Lorber, Vinegar Syndrome, Severin Films and Yellow Veil Pictures. Plays BD-J discs too | Plays discs with no Java. The write is session-only. Turning the player off or unplugging it restores the stored region. No risk of leaving the player set to the wrong region. | One BD-J warm-up disc per power-on. The HDMV disc must go in second. The value is manual. The session is one region, so a disc of the other region may be refused until the player is turned off or unplugged. Uses AU/UK 1.27 addresses. Other models and versions are untested. |
| **3 — region switcher** | one region only, no stick while watching. HDMV discs too. | No Java needed on the watched disc. No stick. No warm-up per session. | Changes the player's stored region. One region at a time. Every change, including the way back, needs a warm-up disc that plays in the region the player is set to now. Without one the player can stay stuck. Only use on a player you can afford to lose. |

### Players and regions confirmed so far (26 Dec 2026)

This table sums up what owners have reported working. "Own region" is the
region the player was sold for. The regions in the method columns are the
regions of the discs that played.

| Player (own region) | Firmware | Method 1: automatic | Method 2: per-disc value | Method 3: region switcher | Method 3: keeps the region? |
|---|---|---|---|---|---|
| AU UB450GN (B) | 1.27 | A, B and A+B discs. Region C untested | A and B. Value `1` plays A and some B discs (The Hurt Locker). A strict B disc needs `2`. HDMV-only discs tested at `1` | `1` = A, `2` = B. Region C untested | Yes: standby, settings change and cold boot |
| EU UB150EF-K (B) | 1.27 | Not confirmed | Not confirmed | `1` = A only. Other values = B. `7` is not region-free | Only after pulling the power cord. A normal power-off resets it |
| EU DP-UB154EG (B) | 1.27 | Yes, reported 26 Dec 2026 with v1.20. Seven Samurai (edition not stated) played after a warm-up disc, and did not play without the stick | Not confirmed | Not confirmed | Not confirmed |
| UK DP-UB450EU-K (B) | 1.27 | Not confirmed | Not confirmed | Blu-ray A (DVD set to 1), reported 15 Dec 2026 | Held after a reboot (owner report). Normal power-off unknown |

**Not confirmed yet:** region C discs, DVD playback (no playback test
reported), US players (reports say the region reverts at boot), Method 1
on UK players and the EU UB150, Method 2 on UK and EU players, and the UB159.

## What you need

- **DP-UB450 or DP-UB150** (tested on the UB450GN in Australia, with UK and
  EU owner reports below). A German owner reported Method 1 working on a
  DP-UB154EG. It may also work on the UB159. See
  "Does this work on other models?" below.
- **A USB drive.** Any size works. Format it as **FAT32**. Most drives already
  are. FAT16 also worked on the tested player.
- **A computer** running Mac, Windows with WSL, or Linux, with Python 3 for
  `make-usb.py`. It is pre-installed on Mac and most Linux systems.
- **A Blu-ray with BD-J that the player can currently play.** This is the
  **warm-up disc** (see [What the words mean](#what-the-words-mean)). Use a
  disc from the player's own region, or a region-free/A+B disc. Most
  major-studio discs have BD-J. To check, look for a `BDMV/JAR/` folder with
  `.jar` files. Do not use a disc from the other region as the warm-up disc:
  with the region switcher it can stop at the region error before its Java
  starts. With the Method 2 helper loaded, a mismatched disc's Java does
  start (measured 29 Oct 2026). If the script does not start, try another
  disc.

**Update your player's firmware first.** Use Setup → System → Firmware Update
on the player itself. Do this before you start, because a region change might
not survive a future update. Tested on firmware 1.27 (Australian UB450GN).
Panasonic's update file name ends in `_V127`. Other versions are untested.
Method 3 uses the same firmware file for its build.

> Warning: you need to be comfortable running commands in a terminal (for example, Terminal on a Mac, or WSL on Windows). If you are not, ask someone else to run the steps for you.

Every method needs the items above. **Method 3** (the region switcher) also
needs:

- **The firmware update file** (`PANA_DVD.FRM`). Download it from the
  manufacturer's support site for the UB450 or UB150. It is the player's own
  firmware update, not an extra file. The player runs this version, and
  `build.py` reads the same file on your computer. One download serves both.
- **unsquashfs**, to extract a file from the firmware:
  - macOS: `brew install squashfs`
  - Linux: `sudo apt install squashfs-tools` (often pre-installed)
  - Windows: use WSL (Windows Subsystem for Linux), then follow the Linux
    instructions.

**[Back to contents](#contents)**

## Common setup

**Step 1 (download) is needed for all three methods. Step 2 (build) is only
for Method 3.** Methods 1 and 2 use the jars that ship in the repository.
They need no firmware file and no `unsquashfs`. `make-usb.py` needs Python 3.

### 1. Download

Clone or download the repository:

```sh
git clone https://github.com/hemmachat/ub450-region-switch.git
```

Or click **Code → Download ZIP** on the [repository page](https://github.com/hemmachat/ub450-region-switch) and unzip it.

### 2. Build BDJ.jar (Method 3 only)

Open a terminal (on Windows, use WSL), go to the repository folder and run:

```sh
python3 build/build.py /path/to/PANA_DVD.FRM
```

Replace `/path/to/PANA_DVD.FRM` with the path to your downloaded firmware file. The script writes `usb-files/BDJ.jar`. Use it in [Method 3](#method-3--region-switcher-no-stick-while-watching). Method 2 uses the helper jar that ships in the repository instead.

The script:
1. Extract the player's boot classes from the firmware
2. Set the debug flag (one byte change)
3. Add the code that runs the region-change script when the disc's Java starts
4. Output `BDJ.jar` into the `usb-files/` folder

You should see output ending with `Done.` and a SHA-256 hash.

**[Back to contents](#contents)**

## Make the USB automatically (optional)

`make-usb.py` asks a few questions, writes the stick for any of the three
methods, and checks every copied file against the repository by SHA-256.
Run it from the repository folder:

```sh
python3 make-usb.py
```

- **Method 1 (automatic, the default):** press Return. It asks for the USB
  path (the mounted drive, for example `/Volumes/USB` on a Mac) and the region
  value for the helper (`1` = A by default, used when the scanner does not
  recognise a disc), then writes the automatic stick: the helper jar,
  `run.sh`, `bd_region.txt` set to `3`, `psr20_value.txt`, the two auto flags,
  and an empty `dvd_region.txt`.
- **Method 2:** choose `2`. It writes the same jar without the auto flags,
  so every BD-J disc uses the value you give (default `1`). For HDMV-only
  discs, copy `usb-files/acfg_region.txt` to the stick root and set the region
  on line 1 (`1` = A, `2` = B, `4` = C).
- **Method 3:** choose `3`. It asks for the Blu-ray region and the DVD
  region (or `skip`), then copies `usb-files/BDJ.jar`. Build it first
  (common step 2), or pass `--jar /path/to/BDJ.jar`.

It only touches its own files. When a Method 2 stick replaces a Method 1 one,
it removes the two auto flags. It asks before it replaces `BDJ_DEBUG`,
`BDJ.jar`, `run.sh` or `bd_region.txt` on a stick that already has them.
`--yes` skips that prompt for scripted use and picks Method 1 unless you pass
`--method`:
`python3 make-usb.py --usb /Volumes/USB --yes` (the automatic stick) or
`--method 3 --bd 2 --dvd skip --yes` (the region-switcher stick).

`make-usb.py` needs Python 3. A manual copy of the helper files needs no
Python. Use the builder or the manual copy in your method's setup section,
not both.

**[Back to contents](#contents)**

## Method 1 — automatic per-disc region

Method 1 plays discs from either region with one USB stick. It needs no
per-disc value: it reads each disc's own region check and sets the player to
match. The quick steps are in [Quick start](#quick-start-method-1). This
section has the files, the checks and the limits.

The auto helper sets the player's PSR 20 to the region the disc needs, then
restores the player interface. Method 2 is folded in. When the scanner finds
no region, it falls back to `psr20_value.txt` (the manual value, default 1).
That file also enables the set.

**Tested 8 Dec 2026 on the AU DP-UB450GN:** Jigsaw (A), The Hurt Locker (B),
Wall-E Criterion (locked A), Before Sunrise Criterion (locked A) and Chernobyl
(A+B) played with the same stick and no settings change. Both Criterion discs
have a very slow BD-J start. The screen stays black for about 30 seconds
before the menu or movie. Wait, and do not power-cycle. A region C disc was
not available, so C is untested.

The scanner knows the disc-side check patterns seen so far. An unrecognised
disc writes what it found to `auto_region.txt` and uses the manual fallback
when the file is on the stick.

### Set up the USB (FAT32)

If you used [make-usb.py](#make-the-usb-automatically-optional), the stick is
ready. Skip to **First run (once)** below.

To copy the files by hand, copy them from the repository's `usb-files/` folder
to the **root** of the stick. One file is renamed: `BDJ-auto.jar` becomes
`BDJ.jar`, because the player only loads that name.

| On the stick (exact name) | Copy from | What it is |
|---|---|---|
| `BDJ.jar` | `usb-files/BDJ-auto.jar` (**rename it**) | the helper |
| `run.sh` | `usb-files/run.sh` | the tool's script |
| `BDJ_DEBUG` | `usb-files/BDJ_DEBUG` (empty) | makes the player load `BDJ.jar`. Leave it empty. |
| `auto_scan.txt` | `usb-files/auto_scan.txt` (empty) | starts the scan |
| `auto_enable.txt` | `usb-files/auto_enable.txt` (empty) | allows the region set |
| `psr20_value.txt` | `usb-files/psr20_value.txt` (**optional**) | the fallback region (1/2/4) for discs the scan doesn't recognise. Omit the file for scan-only. |
| `bd_region.txt` | `usb-files/bd_region.txt` | **edit line 1**: the shipped `1` → `3` |
| `dvd_region.txt` | `usb-files/dvd_region.txt` | **empty the file** (the shipped `1` would set the DVD region to US) |

Do not remove `bd_region.txt` or `dvd_region.txt`. The helper also runs
`run.sh`. Without the region file, the run writes `1`, which closes the `3`
gate after the next power cycle. Without the DVD file, it sets the DVD region
to US.

The stick's root then looks like this:

    BDJ.jar
    run.sh
    BDJ_DEBUG
    auto_scan.txt
    auto_enable.txt
    bd_region.txt     (line 1 is 3)
    dvd_region.txt    (empty)
    psr20_value.txt   (optional)

The jar ships prebuilt. Rebuilding it from source needs the firmware image
and a JDK.

### First run (once)

The player must store the `3` once. With the stick in the player:

1. Unplug the player at the wall, insert the stick, power on. If the player
   shows its USB media menu ("please select a function"), press **Return** to
   leave it.
2. **Wait for the home screen, then about 15 more seconds.** If you insert the
   disc sooner, the player can start it before the stick is ready. The helper
   does not load, and nothing is written.
3. Insert a warm-up disc and wait about 30 seconds. `run.sh` writes the
   Blu-ray region byte as `3`.
4. Unplug the player, then power on once more. That applies the `3`.

To see what the run did, take the stick out and plug it into a computer.
`region_log.txt` should say `Config write VERIFIED: … BD=0x03`. Put the stick
back in the player for the Play steps below.

### Play

Keep the stick in the player.

1. Unplug the player at the wall, insert the stick, power on. Press **Return**
   if the USB media menu appears. Wait for the home screen, then about 15 more
   seconds.
2. Insert a warm-up disc: A+B, or any disc of the player's own region (locked
   is fine). Wait for its menu, then about 10 more seconds while the helper
   loads.
3. Without powering off, eject it and insert the disc you want to watch, from
   either region. The helper writes `auto_region.txt` on the stick
   (`MODE=enabled`, `SET=…`, `RESTORED=…`).

The helper uses `psr20_value.txt` when `auto_scan.txt` is missing. With neither
file, it only loads and logs `MODE=load-only`. That is a safe check that the
class runs.

One setting stays on the player. `run.sh` saves the Blu-ray region byte as `3`
(from `bd_region.txt`), and it stays after a power cycle. With the helper
loaded, that `3` lets discs of either region start. The region the helper sets
(PSR 20) is not saved. It lasts until the player is turned off or unplugged.
With the stick out, the player plays its own region and refuses a disc locked
to another region, with the usual region message. To write the original byte back, see
[How to undo it](#how-to-undo-it).

**[Back to contents](#contents)**

## Method 2 — per-disc value

> **Works since 30 Oct 2026.** The helper sets the region register, then puts
> the player's own interface back, so disc menus keep working (see
> [How it works](#how-it-works)). Verified on the player: Chernobyl (A+B),
> Jigsaw (locked A) and The Hurt Locker (locked B) all played in one session.

One value, `1`, plays the tested locked region A disc **and** the tested locked
region B disc in the same session, with the USB left in the player. **Insert a
warm-up disc first.** Use an A+B disc, or any disc of the player's own region
(locked is fine). It must reach its menu, because the helper loads with the
disc's Java. The helper runs on it and sets the register for the session. The
tested BD-J discs then played. Discs without Java need
[HDMV-only mode](#hdmv-only-discs-no-java).

The region the helper sets is not saved. Turning the player off or unplugging
it clears it, and the player starts again in its own region. The only stored change is the
Blu-ray region byte `3`.

### Set up the USB (once)

This method does not need the `BDJ.jar` you would build. It uses the helper jar that ships in the repository. (Or let [make-usb.py](#make-the-usb-automatically-optional) copy the files for you.)

| On the stick (exact name) | Copy from | Value / action |
|---|---|---|
| `BDJ_DEBUG` | `usb-files/BDJ_DEBUG` (empty) | leave it empty |
| `BDJ.jar` | `usb-files/BDJ-auto.jar` (**rename it**) | the helper (same jar as Method 1) |
| `run.sh` | `usb-files/run.sh` | the tool's script |
| `bd_region.txt` | `usb-files/bd_region.txt` | **edit line 1**: the shipped `1` → `3` |
| `psr20_value.txt` | `usb-files/psr20_value.txt` | leave it (`1`) |
| `acfg_region.txt` | `usb-files/acfg_region.txt` (**optional, HDMV-only**) | the target region on line 1 (`1`/`2`/`4`). When this file is on the stick, the helper writes the in-memory region image at each disc start and skips the BD-J scan and PSR 20 set. Remove it for normal BD-J use. See [HDMV-only discs](#hdmv-only-discs-no-java) |
| `dvd_region.txt` | `usb-files/dvd_region.txt` | **empty the file** (the shipped `1` would set the DVD region to US) |

Do not remove `bd_region.txt`. The helper also runs `run.sh`, and without that
file the run writes `1`, which closes the `3` gate after the next power cycle.
If the stick was used for Method 1 before, delete `auto_scan.txt` and
`auto_enable.txt`. With `auto_scan.txt` present, the scan starts instead of
the fixed value. With both files present, the stick behaves like Method 1.

The jar is the same as Method 1's (`usb-files/BDJ-auto.jar`), built from the
Australian 1.27 firmware. Copy the files to the **root** of the stick.
`docs/region-bitmask-finding.md` explains why this works and what `3` means.

### First run (once)

The player must store the `3` once. With the stick in the player:

1. Unplug the player at the wall, insert the stick, power on. If the player
   shows its USB media menu ("please select a function"), press **Return** to
   leave it.
2. **Wait for the home screen, then about 15 more seconds.** If you insert the
   disc sooner, the player can start it before the stick is ready. The helper
   does not load, and nothing is written.
3. Insert a warm-up disc and wait about 30 seconds.
4. Unplug the player, then power on once more. That applies the `3`.

To see what the run did, take the stick out and plug it into a computer.
`region_log.txt` should say `Config write VERIFIED: … BD=0x03`. Put the stick
back in the player for the Play steps below.

If you ran the tool before, the byte is probably `3` already. A locked region
A disc still shows its region message if you start it **without** the stick.
The byte is not enough on its own. The disc's Java only starts when the helper
is loaded (measured 29 Oct 2026).

### Play

Keep the stick in the player. **Insert a warm-up disc first.** Use an A+B disc
(Chernobyl), or any disc of the player's own region (locked is fine). It must
reach its menu. The helper sets the register about 10 seconds after the disc's
Java starts. The tested BD-J discs then played in that session.

1. Unplug the player at the wall, insert the stick, power on. Press **Return**
   if the USB media menu appears.
2. **Wait for the home screen, then about 15 more seconds.**
3. Insert a warm-up disc: A+B, or any disc of the player's own region (locked
   is fine). Wait for its menu, then about 10 more seconds while the helper
   loads.
4. Without powering off, eject it and insert the disc you want to watch, from
   either region. Disc menus keep working.

Tested on the Australian UB450 (30 Oct 2026): Chernobyl (A+B), Jigsaw
(locked A) and The Hurt Locker (locked B) all played in one session with
working menus, from one patch.

**Region timing.** A newly inserted disc checks the region in its first
seconds, before the helper runs (about 10 seconds after the disc's Java
starts). That is why you start every power-on with a warm-up disc. After that, the
register stays at that value for the session.

### The value to use

| Blu-ray disc | `psr20_value.txt` |
|---|---|
| Locked region A (US) | `1` |
| Locked region B, strict check | `2` |
| Locked region B, lax check (tested: The Hurt Locker) | `1`, `2` or `7` |
| Region C | `4` (not tested) |

Discs do not all check the region the same way. Jigsaw (locked A) accepts only
`1` and refuses `7`. The Hurt Locker (locked B) accepted `7`, and it also
played with the player set to `1`. So `1` is the value to try first. It played
the locked A disc and The Hurt Locker in one session, with no edit between
discs. A locked B disc that checks strictly needs `2`, and then region A discs
stop playing. **Never use a value above `7`.** `255` turned the picture off on
the tested player. If `psr20_value.txt` is on the stick but holds no number,
the helper uses `1`. If the file is missing, the helper only uses the value its
scanner finds. With neither, it logs `MODE=load-only`.

### Change the value

1. Eject the disc.
2. Pull the USB out of the player.
3. On a computer, set the first line of `psr20_value.txt` to the value you
   need. Save the file.
4. Eject the USB from the computer and put it back in the player.
5. Insert a warm-up disc whose Java has not just started: use a different
   playable disc, or power-cycle the player and start with the warm-up disc.
   The helper reads the new value about 10 seconds after the disc's Java
   starts, then restores the player's interface, so the disc's menu keeps
   working.

The helper reads the value when a disc's Java starts. Reinserting the **same**
disc can resume the previous playback instead. The helper then does not run
again, and the new value is not applied. Use another disc, or power-cycle the
player. For the tested discs, `1` needs no change at all.

### Limits

- The USB must stay in the player while watching. Without it the player uses
  its own region (B on the Australian unit) and locked A discs are blocked.
- The helper only runs for Blu-ray discs that have BD-J. It does not change a
  DVD's region. DVD region changes come only from the Method 3 tool, and they
  are not verified yet. For a disc with no Java, see
  [HDMV-only discs](#hdmv-only-discs-no-java).
- A locked B disc that checks strictly needs `2`, which then locks out region
  A discs.
- The player must have the byte at `3` (the first run above).
- **Insert a warm-up disc first.** It must be a BD-J disc the player can play
  without the helper: A+B, or any disc of its own region (locked is fine). It
  must reach its menu. A disc of the other region checks the region in its first seconds,
  before the helper runs. After the register is set, the tested BD-J discs
  played in that session. Discs without Java need the
  [HDMV-only mode](#hdmv-only-discs-no-java) below.

Each time a disc's Java starts, the helper writes **`auto_region.txt`** to the
stick (`patch_result.txt` on the older helper). The file records the
region before the change and the one wanted (`NOW=`, `WANT=`), the region read
back after it (`SET=`), the interface scan (`passing=`, `exact=`) and the
restore (`RESTORED=`). If the region was already right, it says
`already set, patch skipped`. The next disc may not start the helper again.
The file then still describes the earlier disc. If a disc is refused or the
screen stays blank, send that file plus your `psr20_value.txt` (see
[Something not working?](#something-not-working-send-us-these-files)).

### HDMV-only discs (no Java)

New in v1.20. Some discs use the simpler HDMV menu system. They have no
`BDMV/JAR`. Many boutique and smaller-label discs are HDMV-only, for example
discs from Kino Lorber, Vinegar Syndrome, Severin Films and Yellow Veil
Pictures. The helper cannot start on them, so the Java register it sets does
not reach their region check. For these discs the helper writes the player's
in-memory region image instead. It does this from a BD-J warm-up disc. The
next disc start reports that region natively. The stored config file is not
changed, and the write lasts only until the player is turned off or
unplugged.
Confirmed on 14 Dec 2026 on a tester's AU UB450GN (firmware 1.27). Kino
Lorber's *Ilsa* (HDMV-only) and Scream Factory's *Ghost Story* (BD-J) both
played with this stick and the warm-up steps below.

| Movie | Disc | Java | Stick setting |
|---|---|---|---|
| *Ilsa* | Kino Lorber Blu-ray | HDMV-only (no `BDMV/JAR`) | `acfg_region.txt` = `1` |
| *Ghost Story* | Scream Factory Blu-ray | BD-J | `acfg_region.txt` = `1` |

On 15 Dec 2026 the same tester reported six more region A discs playing with
v1.20 on the same AU UB450GN (firmware 1.27). All six are genuine region A
discs and show the region lock screen without v1.20.

| Movie | Disc | Java |
|---|---|---|
| *Five Card Stud* | Vinegar Syndrome Blu-ray | HDMV-only (no `BDMV/JAR`) |
| *Charley One-Eye* | Vinegar Syndrome Blu-ray | HDMV-only (no `BDMV/JAR`) |
| *They Call Her Death* | Yellow Veil Pictures Blu-ray | HDMV-only (no `BDMV/JAR`) |
| *A Fistful of Dynamite* | Kino Lorber Blu-ray | HDMV-only (no `BDMV/JAR`) |
| *Death Squad* | Mondo Macabro Blu-ray | BD-J |
| *The Psychic* (also known as *Sette Note in Nero*) | Severin Films Blu-ray | HDMV-only (no `BDMV/JAR`) |

Stick: the Method 2 files above, with `acfg_region.txt` on the root. Its
first line is the region the HDMV disc needs: `1` = A, `2` = B, `4` = C.
`psr20_value.txt` and the `auto_*` files are ignored in this mode.
`bd_region.txt` must still be `3`, and `dvd_region.txt` must be empty. Do not
add `acfg_probe.txt` (the read-only diagnostic).

1. Unplug the player at the wall, insert the stick, and power on. Press Return
   if the USB media menu appears. Wait for the home screen, then 15 more
   seconds.
2. Insert a warm-up disc (its own region or A+B). It does not need to be the
   target region. Wait for its menu, then 10 more seconds.
3. Check `auto_region.txt` on the stick. It should show `MODE=acfg-write`,
   `ACFG_BEFORE=`, `ACFG_AFTER=1` (or 2/4) and `RESTORED=`. The current
   disc's Java register is not changed.
4. Without powering off, eject it and insert the HDMV disc. It should play.
5. Turning the player off or unplugging it returns it to its stored region.
   The next session needs a warm-up disc again.

If the HDMV disc still shows the region message, send `auto_region.txt`,
`region_log.txt` and the exact message. Do not switch to Method 3. Method 3
also plays HDMV discs, but it stores the region permanently and needs a
warm-up disc for the new region to switch back. See
[Which method should I use?](#which-method-should-i-use).

**[Back to contents](#contents)**

## Method 3 — region switcher (no stick while watching)

> **This method changes the player. A bad write can leave it unusable.**
> Methods 1 and 2 store only the helper's `3`. This method writes the
> player's **own** region setting, and it is stored in the player's config
> file. If the write is
> interrupted, or the value is wrong for your model or firmware, the player
> can end up on the wrong region or stop starting correctly. The tool backs
> up the original bytes on the stick before the first write
> (`.config_backup.txt`, `.bd_backup.bin`, `.dvd_backup.bin`). To restore
> them, create an empty `RESTORE` file on the stick and run it once. That
> recovery has not been tested on every model. **Only use this method on a
> player you can afford to lose.** Tested units: AU UB450GN (keeps the value),
> a UK UB450EU-K (firmware 1.27, plays region A, reported 15 Dec 2026), and
> an EU UB150 (needs the cord pull). Some UK units rewrite their config at a
> clean power-off, so unplug at the wall.
>
> **Check that you can switch back first.** Every change, including
> `RESTORE`, needs a warm-up disc that plays in the region the player is set
> to **now**. After you set region A, that means a region A or A+B disc with
> `.jar` files in `BDMV/JAR`. Without one, the player can stay stuck on
> region A.

This sets the player's own Blu-ray region to one value and keeps it. The stick
is only needed while the tool runs. Remove it for playback. It handles one
region at a time. To play the other region, run it again.

### Set up the USB

Format the USB drive as **FAT32**. Copy these files from `usb-files/` to the
**root** of the stick (or let [make-usb.py](#make-the-usb-automatically-optional)
do it, after building `BDJ.jar`):

- `BDJ_DEBUG` (an empty file, do not open or edit it)
- `BDJ.jar` (the file you built in common step 2)
- `run.sh` (the region-change script)
- `bd_region.txt` (**edit line 1**): `1` = A, `2` = B, `4` = C (table below)
- `dvd_region.txt` ships with `1` (US). **Make the file empty to leave the
  DVD region unchanged**, or put another number on line 1 (table below)
- `DVD_EEPROM` (optional, advanced. **Create an empty file with this name**
  to enable the unverified hardware EEPROM write. See
  [What about DVDs?](#what-about-dvds))
- `diag.sh` (collects diagnostic data, always include it)
- `USB-README.txt` (optional, the same guide for reference on the stick)

The stick should look like this:

```
USB drive (root)
├── BDJ_DEBUG
├── BDJ.jar
├── run.sh
├── bd_region.txt   (1=A, 2=B, 4=C)
├── dvd_region.txt  (default 1 = US, empty = no DVD change)
├── DVD_EEPROM      (optional, create an empty file, leave out normally)
├── diag.sh
└── USB-README.txt  (optional, this guide)
```

**Blu-ray values** (`bd_region.txt`, line 1):

| Disc you want to play | Region | Value |
|---|---|---|
| US, Japan, Korea, South-East Asia | A | `1` |
| Australia, Europe, Africa, Oceania | B | `2` |
| Central/South Asia, Russia, China | C | `4` (not tested) |

A locked Blu-ray disc from another region shows its region message. `7` is not
"all regions": the player falls back to its own region, so on a region A
player it does not play region B discs.

**DVD values** (`dvd_region.txt`, line 1):

| Disc you want to play | Value |
|---|---|
| US, Canada | `1` |
| Europe, Japan | `2` |
| South-East Asia, Korea, Taiwan | `3` |
| Australia, Oceania, Latin America | `4` |
| Russia, India, Africa | `5` |
| China | `6` |
| Region-free (some discs refuse it) | `0` (not verified) |

On some players the DVD value comes back after a restart. The EEPROM copy must
be written too, and that write is not verified yet. See
[What about DVDs?](#what-about-dvds).

### Run it

1. **Unplug the power cord** (or switch the socket off). Do not use the remote.
2. **Plug the USB drive** into the player.
3. **Plug the player back in and turn it on.** Wait for the home screen. Do
   not insert a disc yet.
4. **Insert a warm-up disc: a Blu-ray with BD-J that the player can
   currently play.** Use a disc from the player's current region, or a
   region-free/A+B disc. The
   script starts when the disc menu loads. If only the home screen appears,
   press **Top Menu**. A disc from another region may show a region message
   and never start its Java, so the script does not run from that screen.
5. **Wait about 30 seconds** after the disc menu appears.
6. **If no `region_log.txt` appears on the USB, the script did not run.** Try
   another warm-up disc.
7. **Unplug the player** (not the remote). Leave it off for a few seconds.
8. **Remove the USB drive.**
9. **Plug it back in and turn it on.**

### Check it worked

Plug the USB into your computer. The main file is **`region_log.txt`**
(replaced on every run). It shows the original values, whether the write was
verified, and how far the script got.

- **`Config write VERIFIED`**: the new values are in the config file.
- **`REGION_FREE_OK.txt`**: the script reached the end. It can be missing when
  the player stopped the script early. That alone does not mean it failed.
- **`REGION_FREE_FAILED.txt`**: something went wrong. Check `region_log.txt`
  and `diag_output/` (if present) and attach them to an issue.

The full list of files the tool writes is in
[Something not working?](#something-not-working-send-us-these-files).

### Change region later

- **Blu-ray:** edit `bd_region.txt` (line 1: `1`, `2` or `4`).
- **DVD:** edit `dvd_region.txt` (line 1: `0` to `6`), or make the file empty to
  leave the DVD region alone.

Then repeat [Run it](#run-it) and unplug the player at the end.

**Tip: keep one stick for each region.** Run `make-usb.py` twice, once with
`--method 3 --bd 1` and once with `--method 3 --bd 2` (and the same `--dvd`
choice on both). Label the sticks. To switch, plug in the stick for the new
region and repeat [Run it](#run-it). The disc you use to start the tool must
still play in the region the player is set to now.

Tested on a DP-UB450GN (Australia, firmware 1.27), 26-29 Oct 2026. Jigsaw
(locked A) plays with `1`. The Hurt Locker (locked B) plays with `2`, and with
`7`, which the player treats as its own region. Chernobyl (A+B) plays with any
value. [Method 2](#method-2--per-disc-value) is the way to play both regions
without switching.

**[Back to contents](#contents)**

## How to undo it

**Methods 1 and 2 (the helper):** remove the USB stick and turn the player off
(or unplug it). The player then plays its own region again. The region the helper sets is
never saved. The stored `3` stays on the player. To put the original byte back
as well, follow the steps below.

**Method 3 (region switcher):** the player keeps its new region until you
restore it. To go back to your original region:

1. Create an empty file called **`RESTORE`** on the USB drive (next to the other files)
2. Repeat [Run it](#run-it) in Method 3. Unplug the player, plug in the USB, insert a warm-up disc, and wait. Then unplug it again, remove the USB, plug it back in and turn it on

The player restores your original region from the backup saved during the
first run, including the EEPROM DVD region if it was changed. The backup is
created on the tool's first run. If you ran the tool before, the backup holds
the values from that first run, not necessarily the factory values.

**[Back to contents](#contents)**

## FAQ

### Is this safe? Can it brick my player?

**Methods 1 and 2 are safe to try. Method 3 can leave the player unable to
start.** Methods 1 and 2 store one byte on the player (the Blu-ray region
byte, set to `3`). The region the helper sets is only in memory: turning the
player off or unplugging it clears it, and the player starts again in its own
region. Method 3
changes the player's own region, so read its warning first. With Method 3, the worst case
is a wrong or interrupted write that leaves the player on the wrong region or
unable to start. The backups and `RESTORE` are the recovery. They are untested on some
models. In every case the original values are backed up to the USB drive, and
you can restore them (see "How to undo it"). A factory reset (Setup → System
→ Default Settings) may also restore the original region. It is not tested on
this player. Nothing here modifies the firmware.

The steps switch the player off at the wall on purpose. That stops the player
from saving its old settings over the new region. It is safe outside a
firmware update. Do not do it while the player is installing firmware.

### Will this survive a firmware update?

Unknown. If a firmware update resets the region, repeat the process.

### Does this work on other models?

**Confirmed working: the DP-UB450GN (Australia, firmware 1.27) with Methods
1 to 3, and the UB150EF-K (firmware 1.27) with Method 3. A UK owner reported
Method 3 working on a DP-UB450EU-K. A German owner reported Method 1 working
on a DP-UB154EG. The UB159 is untested.** The
script finds the region settings dynamically, so it adapts to different
firmware layouts.

**DP-UB450EU-K (UK, firmware 1.27):** a UK owner reported Method 3 working
on 15 Dec 2026. They set the Blu-ray region to A and the DVD region to 1, and
the setting held after a reboot. Whether it holds after a normal power-off is
still open. See [Help test US, UK and EU players](#help-test-us-uk-and-eu-players).

**UB150:** works on a UB150EF-K (firmware 1.27) with Method 3. One UB150EF
unit reported that at `1` only region A discs play. Set `2` to return to
region B.

**DP-UB154EG (Germany, firmware 1.27):** an owner reported Method 1 working
with v1.20 on 26 Dec 2026. Seven Samurai did not play without the USB stick.
It played after a European warm-up disc, with no power-off in between. Normal
standby and restart have not been tested yet. Methods 2 and 3 are not
confirmed on this model.

**UB159:** untested. It uses the same firmware family (unencrypted
`PANA_DVD.FRM`) and the same MediaTek MT8581 platform. Download your model's
firmware update and run `build.py` with it.

If you try it on a different model, please report back by opening an issue.

### Which discs don't work with the helper (HDMV-only)?

**Discs with no Java menus (HDMV-only) cannot start the helper. Use
[HDMV-only mode](#hdmv-only-discs-no-java), or
[Method 3](#method-3--region-switcher-no-stick-while-watching).**

Methods 1 and 2 need a disc that runs Java (BD-J). Some discs use the simpler
**HDMV** menu system, which has no Java. The release year does not tell you.
BD-J is optional, and new discs from smaller labels can still be HDMV-only.

[HDMV-only mode](#hdmv-only-discs-no-java) sets the player's session region
from a BD-J warm-up disc, then plays the HDMV disc. You still need one warm-up
disc per power-on. [Method 3](#method-3--region-switcher-no-stick-while-watching)
also plays HDMV discs without a warm-up. It stores the region, though, and
needs a region A or A+B BD-J disc to switch back.

Check a disc: open it on a computer and look for `BDMV/JAR`. A JAR folder with
`.jar` files means BD-J, and the helper can run. No JAR means HDMV-only.

Known HDMV-only examples. This list is not exhaustive, and the JAR folder is
the only reliable test:

- Sony's 2005 Blu-ray test disc *Charlie's Angels: Full Throttle*. It was
  authored in HDMV and went only to hardware makers. It was never sold, so you
  cannot buy it.
- Fox's first wave (Nov 2006): Fantastic Four, Kingdom of Heaven (Director's
  Cut), Kiss of the Dragon, The Transporter
- Warner rental discs (movie + trailers, often HDMV even when the retail
  version is BD-J)
- Many smaller/European/German BD-R releases
- Some recent discs from smaller labels. The disc reports (BDInfo) we checked
  show no BD-Java for the 2022 Kino Lorber Blu-rays of Invasion of the Body
  Snatchers, Murphy's Law and The Antichrist. The project has also seen
  reports of no BD-Java for Deadly Blessing (Kino Lorber) and for The Funhouse
  and Creepshow (Scream Factory). Other Scream Factory discs, such as [REC] and
  Deadly Friend, do have it, so check each disc
- Kino Lorber's *Ilsa* (Blu-ray). A tester confirmed it has no `BDMV/JAR` and
  it played with [HDMV-only mode](#hdmv-only-discs-no-java)
- Five more region A discs a tester confirmed have no `BDMV/JAR` and play
  with [HDMV-only mode](#hdmv-only-discs-no-java): Vinegar Syndrome's *Five
  Card Stud* and *Charley One-Eye*, Yellow Veil Pictures' *They Call Her
  Death*, Kino Lorber's *A Fistful of Dynamite*, and Severin Films' *The
  Psychic* (also known as *Sette Note in Nero*)

The BD-J discs this project tested (Jigsaw, The Hurt Locker, Wall-E, Before
Sunrise, Chernobyl) all played. The v1.20 HDMV-only path was confirmed on two
AU UB450GN players (firmware 1.27). On ours, Jigsaw (locked A) played as the
next disc. On a tester's player, Kino Lorber's *Ilsa* (HDMV-only) played
after a warm-up disc, and Scream Factory's *Ghost Story* (BD-J) also played
with the v1.20 stick. On 15 Dec 2026 the same tester reported six more region
A discs playing with v1.20: the five HDMV-only discs above, and Mondo
Macabro's *Death Squad* (BD-J). If a disc's menu appears but the helper leaves
no entry on the stick, check for the JAR folder before assuming the helper
failed.

### How do I check the disc has BD-J?

**Put the disc in a computer and look for a `BDMV/JAR` folder with one or more
`.jar` files.**

1. Put the disc in a computer with a Blu-ray drive.
2. Open the disc and go into the `BDMV` folder.
3. Look for a `JAR` folder containing one or more `.jar` files.
4. If `BDMV/JAR` is missing or empty, the disc has no BD-J. The helper cannot start on it. Use [HDMV-only mode](#hdmv-only-discs-no-java) or [Method 3](#method-3--region-switcher-no-stick-while-watching).

No Blu-ray drive? A disc image or backup folder shows the same `BDMV/JAR`
structure in MakeMKV or any Blu-ray tool. The disc menu must also actually
start on the player. If only the player's home screen appears, press
**Top Menu** on the remote.

### What about DVDs?

**DVD region changes have not been verified on real hardware yet.** The
player keeps the DVD region in the config file and in a second copy in the
hardware EEPROM. It reads the EEPROM copy at every boot. The script always
writes the config file. It writes the EEPROM **only when an empty
`DVD_EEPROM` file is on the USB**. The EEPROM step is the only write outside
the config file, and it has not been verified on real hardware yet. By
default the tool sets DVD to region 1 (US). Put a `dvd_region.txt` file on the
USB to choose 0-6.

The EEPROM step has extra requirements. The config file value must differ from
the one you are setting. Exactly one device must match. `/proc/mtd` must give
a size for every MTD partition it considers. If more than one device matches,
it refuses to write and logs `EEPROM write REFUSED`. The matching device is
backed up to `.eeprom_dvd_backup.bin` before any write. If you enable
`DVD_EEPROM`, check `region_log.txt`: `EEPROM write SUCCEEDED` means it
verified. `REFUSED` means it stopped safely. If the DVD region still doesn't
stick, send the `diag_output/` folder. Even with a verified EEPROM write, we
still need to confirm the correct device on more models. The files to send are
listed in [Something not working?](#something-not-working-send-us-these-files).

DVD uses one region number (0-6). `0` is the region-free value. This is **not
verified** on these players. The firmware reads the DVD region from the
hardware EEPROM at boot, and the EEPROM copy is only written when the advanced
`DVD_EEPROM` file is on the USB. Setting `dvd_region.txt` to `0` changes only
the config file, which the player may override at boot. A few older RCE DVDs
also refuse a region-0 player.

### Can the player be made region-free (play A and B at the same time)?

**Not for every disc, but the tested set plays with [Method 1](#method-1--automatic-per-disc-region) (the automatic helper).**
Jigsaw (locked A), The Hurt Locker (locked B), Wall-E and Before Sunrise
Criterion (locked A) and Chernobyl (A+B) all played with the same stick,
working menus and no per-disc value. Start every power-on with a warm-up disc (A+B,
or any disc of its own region, locked is fine).
v1.20 adds the
[HDMV-only mode](#hdmv-only-discs-no-java). Kino Lorber's *Ilsa* (HDMV-only)
played with it on a tester's AU UB450GN, and Scream Factory's *Ghost Story*
(BD-J) also played with the v1.20 stick. The helper sets the region
register, then puts the player's own interface back. Leaving that replacement
in place is what used to leave disc menus dead (Jigsaw, 29 Oct 2026).

That is not a universal guarantee. Discs check the region differently. The
tested locked A disc accepts only `1` (it refused `7`). The tested locked B
disc is lax: it plays at `1`, `2` and `7`. A locked region B disc that checks
strictly needs `2`, and then region A discs stop playing. Values above `7` are
unsafe. `255` blanked the picture. For a disc the scanner does not recognise,
[Method 2](#method-2--per-disc-value) uses `psr20_value.txt` as the manual
value. [Method 3](#method-3--region-switcher-no-stick-while-watching) (set
the player's own region, no stick) is still the simpler route for one region,
and it also plays HDMV discs. It stores the region, though, and the way back
needs a warm-up disc for the new region.

True region-free firmware for every disc is not provided by this project.
The technical reason is in `docs/region-bitmask-finding.md`.

### Which USB port should I use?

The UB450 has one USB port on the front. Other models may have front and rear
ports. Use either one.

### Can I leave the USB in during normal use?

**Yes for Methods 1 and 2. No for Method 3.**

- **Method 3 (region switcher):** remove the stick after the run. The script
  only has to run once per region change. `BDJ_DEBUG` changes how the player
  loads disc software.
- **Methods 1 and 2 (the helper):** yes, the stick must **stay in the
  player**, because the helper runs when each disc starts. The disc's menu
  keeps working. The helper restores the player's own interface right after
  it sets the region. See
  [Method 1](#method-1--automatic-per-disc-region).

If a disc ever shows a blank screen, remove the USB and power-cycle the player.
With no stick, the player behaves normally.

### The screen goes blank and stays blank

**Wait 30 to 60 seconds first.** The disc's menu software is loading from the
USB. If the screen stays blank for more than 2 minutes, remove the USB, unplug
the player, plug it back in, and turn it on.

With the helper (Methods 1/2), a blank screen right after a disc starts can
also be a very slow disc menu. The two Criterion discs tested stay black for
about 30 seconds before the menu. Wait at least that long before you
power-cycle. If the menu never appears, remove the USB, power-cycle, and
insert the disc again without the stick. The film should play in the player's
own region.

### The disc menu appears but the remote does nothing

**This was a bug in the helper before 30 Oct 2026 and is fixed in the current
version.** The helper used to replace the player's interface object and leave
it in place. The disc's Java then lost its key handling. Jigsaw showed its top
menu, Home worked, and no other key did anything. The helper now puts the player's own interface back right after it
sets the region. See [How it works](#how-it-works).

If it still happens, the helper did not load. Check `auto_region.txt` on the
stick for a `MODE=enabled` line and a `RESTORED=` line (`patch_result.txt` on
the older helper). The line `already set, patch skipped` means the helper
loaded and made no change, so no `RESTORED=` line appears. If all of these are
missing, the run did not load at all. Power-cycle with the stick in. Wait for
the home screen plus about 15 seconds, then insert the disc again.

### The region went back to the old value after a reboot

**Unplug the player after the run instead of using the remote.** The tool
logs `Config write VERIFIED` when the new value is in the config file. If the
next run's `Before:` line shows the old value, the player wrote its own copy
of the settings back over the file. This can happen at a clean power-off on
some UK, US and EU units (confirmed on a UK player, 26 Oct 2026). The
Australian unit has not shown it, but the unplug step is safe there too. An
EU user confirmed that pulling the cord keeps the change, and the tool's
closing log says the same.
Send `region_log.txt` and `.config_dump.bin` from both runs, plus your model
and firmware version. The full list is in
[Something not working?](#something-not-working-send-us-these-files). US and
UK testers are also checking whether a normal power-off keeps the value. See
[Help test US, UK and EU players](#help-test-us-uk-and-eu-players).

### An older version wrote `7`. Why did a disc play then?

`7` is not an "all regions" value on stock firmware. The player falls back to
its own region. If a disc played, region A was actually loaded. Either the
value had been set to `1` by an earlier test or manual run, or the player was
still using the region it loaded at startup. A written value only takes effect
after the next power cycle. The current version writes `1` explicitly. The
`Before:` line in `region_log.txt` shows the value that was in the file.

### The build script fails on my firmware file

It stops with an error instead of guessing:

- **`Error: no SquashFS filesystem found in firmware file.`**: the file is
  encrypted. Use the `PANA_DVD.FRM` update file for a UB450 or UB150. The
  BD-Java classes are the same across the platform.
- **`Error: unsquashfs not found.`**: install it first (see
  [What you need](#what-you-need)).
- **A `ValueError` such as `Pattern 04 B3 00 6D not found in class file` or
  `Last bytecode is … expected return`**: your firmware's classes differ from
  the tested one (AU 1.27). Nothing has been changed on the player. Open an
  issue with your model and firmware version.

The player side also stops safely. If the region keys are not where the tool expects them, it writes `REGION_FREE_FAILED.txt` with the reason (see [Something not working?](#something-not-working-send-us-these-files)).

**[Back to contents](#contents)**

## Something not working? Send us these files

**Send `region_log.txt` and `.config_dump.bin` from the failed run, plus the
file for what happened below.** Everything is written onto the USB stick by the
tool. Copy the files off the stick after **each** run, because most are
overwritten on the next run.

These two always help:

| File | What it tells us |
|---|---|
| `region_log.txt` | The whole run: the `Started:` time, the `Before: DVD=0x…, BD=0x…` values, `Config write VERIFIED` or `MISMATCH`, and the last checkpoint reached if the player stopped the script early. |
| `.config_dump.bin` | A copy of the player's config file from that run. It shows whether the region bytes are at the expected offsets on your model. |

Then add the one that matches what happened:

| What happened | Also send |
|---|---|
| The script stopped early (`REGION_FREE_FAILED.txt` appears) | That file. Its text names the reason (`config file not found`, `BD region key not found`, `value offset out of range`, `invalid BD region`, …). `REGION_FREE_OK.txt` can be missing even when the write worked. The `Config write VERIFIED` line is what counts. |
| The region went back to the old value after a power-off | The files from the run **before** and the run **after** the power-off, renamed `log-1.txt`, `log-2.txt`, … so they do not overwrite each other. The second run's `Before:` line is the answer. |
| The values look wrong from the start | `.config_backup.txt`, `.bd_backup.bin`, `.dvd_backup.bin`, `.bd_offset.txt`, `.dvd_offset.txt`. These are saved on the **first** run only, so they hold the values from before the tool wrote anything. |
| A DVD region does not stick, or you used `DVD_EEPROM` | `.eeprom_dvd_backup.bin`, `.eeprom_device.txt` (if present) and the `diag_output/` folder. |
| The helper refuses a disc | `auto_region.txt` (written on the stick each time a disc's Java starts, or `patch_result.txt` on the older helper), plus the current `bd_region.txt` and `psr20_value.txt`. |
| The disc menu shows but the remote does nothing (helper) | `auto_region.txt` (or `patch_result.txt` on the old helper), `psr20_value.txt` and `bd_region.txt`. The fixed helper logs `RESTORED=`. If the file shows `SET=` and no restore line, the helper did not find the player's interface object. The line `already set, patch skipped` means the helper made no change. Send the file. A locked disc from another region as the warm-up disc is refused before the helper runs. Insert a warm-up disc first. |
| Nothing above explains it | The `diag_output/` folder. See below. |

**`diag_output/`** is a deeper read-only check. `run.sh` runs `diag.sh`
automatically at the end, so the folder is already on the stick after a run
that reached the end. If the script stopped early and there is no folder,
rename `run.sh` to `run-region.sh`, rename `diag.sh` to `run.sh`, and do one
more run. The folder contains `diag_log.txt`, copies of the player's config
files, small dumps of the storage devices (`*.bin`) and `strace_bdpprog.txt`.
It only reads. It writes nothing.

**Hidden files:** `.config_dump.bin`, `.config_backup.txt`, `.bd_backup.bin`,
`.dvd_backup.bin`, `.bd_offset.txt`, `.dvd_offset.txt`, `.eeprom_dvd_backup.bin`
and `.eeprom_device.txt` start with a dot, so Finder hides them. Press
<kbd>⌘</kbd>+<kbd>⇧</kbd>+<kbd>.</kbd> on a Mac (or use `ls -a` in a terminal)
to see them.

Also write down: your **model number** (back label, e.g. `DP-UB450`), the
**firmware version** (shown in the player's setup menu), which **disc** you used
and what region it is, and the exact text of any message on screen. A photo of
the screen helps.

**[Back to contents](#contents)**

## Help test US, UK and EU players

**If your US, UK or EU player shows the old region again after a clean
power-off, your logs answer the open question.** On some US, UK and EU units,
the player writes the region but shows the old value again after a clean
power-off. If you have such a player and a disc from another region, run the
test below. On a US player, use the `us/` packet (writes `2`). On a UK/EU
player, use the `uk/` packet (writes `1`). Both are in
[the 29 October 2026 release](https://github.com/hemmachat/ub450-region-switch/releases/tag/v5.16),
the last one that includes them.

**Update 15 Dec 2026:** a UK owner reported Method 3 working on a
DP-UB450EU-K (firmware 1.27), with the Blu-ray region set to A and the DVD
region to 1. The setting held after a reboot. Whether a normal power-off
keeps it is still open. That is the open question.

1. **Run 1: write the value.** Unplug the player, insert the USB, plug the
   player back in, and turn it on. Insert a warm-up disc and wait about 30
   seconds. Rename `region_log.txt` on the USB to `log-1.txt`,
   and copy `.config_dump.bin` to `dump-1.bin`.
2. **Run 2: normal power-off.** Press the power button on the remote, turn the
   player on, insert the disc again, and wait about 30 seconds. Copy
   `region_log.txt` to `log-2.txt` and `.config_dump.bin` to `dump-2.bin`. The
   line starting with `Before:` answers the question.
3. **Run 3: only if Run 2 shows the old value.** Insert the disc, wait about
   40 seconds, pull the power cord, plug it back in, insert the disc again,
   and wait about 30 seconds. Copy `region_log.txt` to `log-3.txt` and
   `.config_dump.bin` to `dump-3.bin`.

Send `log-1.txt`, `log-2.txt`, `log-3.txt`, `dump-1.bin`, `dump-2.bin` (and
`dump-3.bin` if you did Run 3), `.config_backup.txt` if it is on the stick,
plus your model and firmware version, in a
[GitHub issue](https://github.com/hemmachat/ub450-region-switch/issues). The
dot-files are hidden in Finder. Press <kbd>⌘</kbd>+<kbd>⇧</kbd>+<kbd>.</kbd>.

**[Back to contents](#contents)**

## How it works

The player has a BD-Java debug mode that loads boot classes from a USB drive.
The build script takes the boot classes from your firmware file and makes a
small change so they can run a shell script. It then packages the result as
`BDJ.jar`. When you insert a disc with the USB plugged in, the script runs. It
makes these changes:

1. **Config file write.** It writes the Blu-ray region to the config file. It
   also writes the DVD region unless `dvd_region.txt` is empty. This works on
   the tested Australian player. On some UK, US and EU units the value does
   not survive a reboot: see
   [The region went back to the old value after a reboot](#the-region-went-back-to-the-old-value-after-a-reboot).
   The DVD region also needs the EEPROM write below to survive a reboot.
2. **EEPROM direct write.** It writes the DVD region to the hardware EEPROM at
   offset `0x200`, where the firmware reads it at every boot. This is off
   unless a `DVD_EEPROM` file is on the USB. See
   [What about DVDs?](#what-about-dvds).

The Blu-ray region byte is set to the value in `bd_region.txt`: `1` = A,
`2` = B, `4` = C, or `3` for the Methods 1 and 2 helper. It is not set to
"all regions". The player stores any byte, but it uses its own region
for values it does not recognise as a region. The helper uses that behaviour.
With the byte at `3` **and the helper loaded**, the player starts the disc's
Java. The disc's own check then compares its region with the player's region
register (PSR 20). The helper sets that register to the region the disc needs:
the scanned value in Method 1, or `psr20_value.txt` in Method 2. The check runs
in the disc's first seconds, before the helper's patch about 10 seconds after
the disc starts. A freshly inserted locked disc is therefore refused (measured
30 Oct 2026, with PSR 20 patched at 10 s and at 90 s). Start with a warm-up
disc (A+B, or any disc of its own region, locked is fine). The helper runs on
it and sets the register. The tested BD-J discs then
played in that session. After setting the register, the helper puts the
player's own interface back, which keeps disc menus working. With the stick
out, a locked disc is refused before its Java starts (29 Oct 2026). See
`docs/region-bitmask-finding.md`.

**The menu freeze, fixed (30 Oct 2026).** Until 30 Oct, the helper replaced
the player's interface object and left it in place. That object has none of
the player's data, so the disc's Java lost its key handling: the top menu
appeared, Home worked, and no other key did anything. An experiment that
installed the object without writing the register froze the menu the same
way. That proved the cause was the replacement, not the region value. The
helper now sets the register, then **puts the player's own object back**. It
scans writable memory for the object whose vtable is the player's misc
interface, accepts it only when its backend member points at real code, and
restores the pointer. The replacement now lasts milliseconds.
`patch_result.txt` shows the whole chain: `get20 before=2`, `target written`,
`get20 after=1`, `cand=… vt=c99a30 ok`, `passing=1`, `restored=…`,
`get20 real=1`.

For a disc with no Java, the helper cannot run on that disc. In HDMV-only
mode, it runs on the BD-J warm-up disc and writes one byte in the player's
in-memory ACFG region image. The player's own disc-start code reads that image
and reports the region to the next disc. The stored config file is not
written, so turning the player off or unplugging it resets it. The DVD region
defaults to 1 (US) unless a `dvd_region.txt` file on the USB overrides it. The original values
are backed up to the USB first. No firmware is modified. No network connection
is needed.

**[Back to contents](#contents)**

## Building from source

The `build/build.py` script does everything:

1. Extracts the boot classes from the firmware update file
2. Applies the modifications needed to run the region-change script
3. Packages everything into a standard JAR

It requires Python 3 and `unsquashfs`. If you already have `BDJ.czf` extracted,
you can pass it directly instead of the firmware file.

No proprietary code is included in this repository. The build script operates on files you obtain from your own player's firmware.

**[Back to contents](#contents)**

## Tests

Run every suite from the repository root:

```sh
sh tests/test_run.sh                     # offsets and region write logic
sh tests/test_pairwise.sh                # pairwise target selection
sh tests/test_targets_pict.sh            # 651-check PICT suite (slow)
sh tests/test_eeprom_pairwise.sh         # DVD EEPROM guards
sh tests/test_us_portability.sh          # bash -n portability
sh tests/test_tmo.sh                     # timeout wrapper fallback

python3 tests/test_setup_usb.py          # make-usb.py: PICT matrix, all three layouts, refusals
python3 tests/test_build_py.py           # build/build.py: patch, exec, jar
python3 tests/test_diag_sh.py            # diag.sh: writes only to the USB
```

The tests need `python3`, `javac`/`javap` for the class-file suites, and a
shell. They do not need a player or a firmware file.

**[Back to contents](#contents)**

## Sources and references

- Blu-ray region codes (PSR 20): [libbluray player settings](https://videolan.videolan.me/libbluray/player__settings_8h.html). The player accepts `1` (A), `2` (B) and `4` (C) as single region codes.
- DVD region codes: [DVD region code standard](https://en.wikipedia.org/wiki/DVD_region_code).
- BD-Java debug mode: a standard feature of the CVM runtime used in MediaTek-based Blu-ray players.

What the player actually does with these values, including why `7` falls back to its own region, is in [How it works](#how-it-works).

**[Back to contents](#contents)**

## Changelog

**v1.20 (15 Dec 2026).** HDMV-only discs: session region write.

- **What changed.** The helper can write the player's in-memory ACFG region image from a BD-J warm-up disc (`acfg_region.txt`). The next disc start then reports that region natively, so an HDMV-only disc plays. The write is one byte at `image + 237`, read back through the getter. The stored config file is not touched. Turning the player off or unplugging it resets the write.
- **Why the old helper missed it.** The Java PSR 20 write happens on the Java side only. An HDMV disc starts no Java. The player's disc-start code reads the ACFG image (`0x80fe4e` -> `0x80fe5c`). The first attempt called the ACFG setter directly. It blocked in the BD-J thread and blanked the test player. The shipped path reads the image pointer and size with the read-word stub and uses the native copy write. The setter is not used.
- **Tested 14 Dec 2026, AU UB450GN (firmware 1.27).** Read-only probe: `ACFG_NOW=2`. Warm-up write: `ACFG_BEFORE=2`, `ACFG_AFTER=1`, `RESTORED=4c142af0`. Jigsaw (locked A) then played as the next disc with the helper not setting PSR. The stored file byte 237 read `03` (unchanged). On a second AU UB450GN (firmware 1.27), a tester played Kino Lorber's *Ilsa* (HDMV-only) after a BD-J warm-up disc. Scream Factory's *Ghost Story* (BD-J) also played with the v1.20 stick.
- **Limits.** One BD-J warm-up per power-on. The target HDMV disc cannot start the helper. The session region lasts until the player is turned off or unplugged. Uses AU/UK 1.27 addresses (US V113 differs). The region is chosen with `acfg_region.txt`.
- **Artifacts.** `usb-files/BDJ-auto.jar` (1,310,540 bytes, SHA-256 `55087da5ba9eb6a05db9b83f5adabbcbc6f92ff7365f2d492d730ba1772af5b5`). `usb-files/acfg_region.txt`. README and USB-README updated. Released 15 Dec 2026 after the tester confirmation. The code and jar are unchanged from the 14 Dec pre-release.
- **Docs.** The method chooser is now a three-step guide: try Method 1, check `BDMV/JAR` if a disc fails, and use Method 3 only when no stick is wanted. Method 2's two modes are named at the top, and the guide defines BD-J, HDMV-only and warm-up disc.

**v1.19 (8 Dec 2026).** The USB builder now writes the stick each method documents.

- **Method numbering aligned.** `make-usb.py --method 1` builds the automatic stick: `BDJ-auto.jar`, `run.sh`, `auto_scan.txt`, `auto_enable.txt`, `psr20_value.txt` and `bd_region.txt` set to `3`, with `dvd_region.txt` empty. `--method 2` builds the per-disc value stick: the same jar, no auto flags. It also removes stale flags when a Method 1 stick is rebuilt as Method 2. `--method 3` is the region switcher. `--yes` without `--method` picks Method 1.
- **The Method 1 file table was missing two required files.** `bd_region.txt` must have `3` on line 1, or `run.sh` writes `1` and closes the gate. `dvd_region.txt` must be empty, otherwise the DVD region is set to US. Both are now listed and written by the builder. Method 2's section now warns to delete leftover auto flags.
- **Tests.** `tests/test_setup_usb.py` is driven by a PICT pairwise model, `tests/setup_usb.pict` (15 cases: methods, values, refusals, jar presence). Both fixes were mutation-proved. No jar changed.

**v1.18 (8 Dec 2026).** The auto region helper: one setting for every tested disc, with the per-disc value (the old Method 1) folded in.

- **What it does.** The helper scans the playing disc's own BD-J classes at 10 s. It finds the region constants the disc's check uses: a `getPSR(20)` comparison, a bitmask test, or a single `REGION_x` string as a last resort. It sets PSR 20 to one of them and restores the player's own misc interface, so disc menus keep working. Tested on the AU UB450GN with one stick and no settings change: Jigsaw (A), The Hurt Locker (B), Wall-E Criterion (locked A), Before Sunrise Criterion (locked A) and Chernobyl (A+B). Region C is untested (no disc). Both Criterion discs start very slowly: the screen stays black for about 30 seconds before the menu. Wait, and do not power-cycle.
- **Method 1 is folded in.** When the scanner finds no region it falls back to `psr20_value.txt` (the manual value, default 1). That file also enables the set. Without it and without `auto_scan.txt`, the helper only loads and logs `MODE=load-only`.
- **Restore tie-break.** Wall-E exposed a case with two adapter-shaped objects in memory (`passing=2`). The v5.17 exactly-one rule refused to restore, leaving the fake interface in (menu freeze, blank). The helper now restores the single candidate, or the candidate whose backend vt is the real `0xc99a30` (several exact → any, same backend). It refuses only when none matches. Test-first via `--sel` cases in `test_auto_region.py` (`tests/auto_select.pict`). The test also caught a `StringBuilder` in a new print, which the player's CVM lacks.
- **Artifacts.** `usb-files/BDJ-auto.jar` (1,309,507 bytes, SHA-256 `a61b5fbfed49463c4f6017ef585cf5814d8e04eaf7acafb746bd431d9319d200`). Stick layout and steps are in [Method 1](#method-1--automatic-per-disc-region). `usb-files/USB-README.txt` was updated.

**v5.17 (30 Oct 2026).** The per-disc helper restores the player's own interface. Disc menus keep working.

- **The menu freeze is fixed.** The helper used to replace the player's misc-interface object at `0x010fec00` and leave it there. That object holds none of the player's data, so the disc's Java lost its key handling (Jigsaw, 29 Oct 2026). An experiment that installed the object without writing the register froze the menu the same way. That proved the replacement was the cause, not the region value. The helper now sets PSR 20. It scans writable memory for the player's real object (first word = the misc-interface vtable `0xc92b20`) and accepts it only when its `+0x10` backend points at real code. It then writes it back. The replacement lasts milliseconds. `patch_result.txt` shows `scan ranges=`, one `cand=` line per match, `passing=`, `restored=` and `get20 real=`. Verified on the player: Chernobyl (A+B), Jigsaw (locked A) and The Hurt Locker (locked B) all played with working menus in one session (30 Oct 2026).
- **Start each power-on with a warm-up disc** (A+B or the player's own region). A disc checks the region in its first seconds, before the helper runs (~10 s after the disc's Java starts). Later discs in the session see the register already set. The helper still reads PSR 20 first and skips everything when it already matches `psr20_value.txt`.
- `usb-files/BDJ-region-helper.jar` rebuilt (1,305,156 bytes, SHA-256 `264c55126dae11b5dcababea5e92eea040157eaa00cd362634abc78ae4432d14`). `test_regionpatch_value.py` now has 12 checks (the map-permission parser, the restore path and the masked scan target). The ARM stubs are emulated under QEMU (12 checks, `testing/inprocess-experiment/experiments/restore/run_emu.sh`). During development the restore was gated by a `restore_enable.txt` file on the stick. The shipped helper always restores.

**v5.16 (29 Oct 2026).** Per-disc helper demoted to experimental. Documentation and builder only. `run.sh` and the helper jar are byte-identical to v5.15, so nothing that runs on the player changed.

- **Method 1 is now experimental. Method 2 is the recommended method.** The README intro, method table, Method 1 heading (anchor is now `#method-1--play-both-regions`), limits and FAQ say so. So do `usb-files/USB-README.txt` and `docs/region-bitmask-finding.md`. `make-usb.py` labels Method 1 experimental, offers Method 2 as the default answer, and `--yes` without `--method` now writes a Method 2 stick. Its next-steps text warns about the menu limit. Test: `tests/test_setup_usb.py`: "No --method picks the recommended method" (written failing first. The default built the Method 1 stick before the change).
- With the helper loaded and the region set correctly, Jigsaw's top menu appeared but Left, Right and Play did nothing (Home still worked). `patch_result.txt` showed `get20 before=2`, `value file=1`, `get20 after=1`, so the value was applied. This is the helper, not the disc. The same stick and value played the same disc earlier that day. The break may depend on pressing keys after the value is applied (~10 s after the disc's Java starts). It is not confirmed. Method 1 (Play, Limits, FAQ) now says to use Method 2 for a disc that needs its menu. `docs/region-bitmask-finding.md` records the run.
- Corrected an earlier claim: the byte `3` alone does not open the native gate. With the stick **out**, a Jigsaw start at `3` stops at the region-error screen before its Java runs (29 Oct 2026). The gate only opens while the helper is loaded.
- Every current-facing doc was re-checked against the code, the firmware and the 29 Oct runs. Updated `usb-files/USB-README.txt` (region switch first, timing and gate corrections) and `docs/region-bitmask-finding.md` (status "answered", helper section experimental). Also updated the status headers on the v5.13 to v5.15 release notes, `tests/README.md` (Python suites listed, PICT count corrected 630 to 651), and the `RegionPatch.java` header comment. All README anchors verified.

**v5.15 (29 Oct 2026).** Guided USB builder, a `diag.sh` fix and unit tests.

- New `make-usb.py`: asks which method and the values, then writes the stick for Method 1 or Method 2. It checks every copied file against the repository by SHA-256 and refuses values above `7`, invalid regions, a missing USB path and a missing `BDJ.jar`. See [Make the USB automatically](#make-the-usb-automatically-optional).
- `usb-files/diag.sh` now honours a `USB` override (`USB=${USB:-/mnt/sda1}`). It used to hard-set the player path and write its marker outside the chosen folder. Same behaviour on the player.
- Unit tests were added for every script that had none. `build/build.py`: permission flip, `Runtime.exec` injection, jar packaging. `downgrade_class.py`: class 48, StackMapTable removed. `build_inprocess.add_probe_call`: static `go()` entry point, the 29 Oct blank-screen bug. `diag.sh`: completes, writes only to the USB folder. `make-usb.py`: both layouts, refusals, no overwrite without confirmation. Each was mutation-proved. See [Tests](#tests).

**v5.14 (29 Oct 2026).** Per-disc helper default and the measured single-value result.

- The helper's fallback value (used when `psr20_value.txt` is missing or unreadable) is now `1` instead of `7`. Measured 29 Oct 2026: `1` plays the locked region A disc **and** the locked region B disc tested (The Hurt Locker) in one session. `7` makes strict A discs refuse. `usb-files/BDJ-region-helper.jar` rebuilt with `PROBE_METHOD=go` (1,303,267 bytes, SHA-256 `3ed5effad1233c9d46f00f4e45b7c6793fea741b1a8e62fb9332acc0aa48dd6e`). Never use a value above `7`. `255` blanks the picture.
- Documented that the register set by the helper persists across disc swaps. It is not rebuilt at disc insert, correcting the 28 Oct note, so the stick must stay in the player while watching. A value change only applies when a disc's Java starts fresh: a different disc or a power cycle. Reinserting the same disc can resume playback without re-running the helper.
- Confirmed end-to-end on the player, 29 Oct 2026: with the built stick (helper default `1`), Jigsaw and The Hurt Locker both played.
- New `usb-files/psr20_value.txt` (value `1`), so the recommended method needs no manual file creation.
- README restructured around the two ways to use it. **Method 1 (both regions, recommended)** comes first: no build needed, the helper jar ships in the repo. **Method 2 (region switcher)** follows. Shared setup and value tables stay in one place.
- Tests: `test_regionpatch_value.py` now covers 0-255 parsing, the `1` default, static `go()` injection, and that the shipped jar matches a fresh build of the source (6 checks).

**v5.13 (29 Oct 2026).** Blu-ray values and documentation.

- `bd_region.txt` now accepts `3`, `5` and `6` as well as `1`, `2` and `4`. The player stores any of them but uses its own region for values it does not recognise. `3` is the value the per-disc helper needs. The error message lists `1`/`2`/`4` only, plus `3` for the helper.
- Fixed a shell portability bug: the MTD size parsing used a `case` pattern inside `$( )`, which bash 3.2 rejects, so `bash -n` failed on the script. Rewritten without `case`. `tests/test_us_portability.sh` now checks `bash -n`.
- Documented the per-disc Blu-ray helper (README, `USB-README.txt`). With the region set to `3`, a BD-J jar sets the region register from `psr20_value.txt` about 10 seconds after a disc starts. Tested 29 Oct 2026: Jigsaw (locked A) with `1`, The Hurt Locker (locked B) with `7`, Chernobyl (A+B) with any value. No restart needed. The helper jar ships as `usb-files/BDJ-region-helper.jar` (copy it as `BDJ.jar` instead of the tool's).
- README restructured into one step-by-step flow, with separate Blu-ray and DVD value tables. The measured behaviour of each value is in `docs/region-bitmask-finding.md`.
- Added the reference section "Something not working? Send us these files". It lists every file the tool writes to the USB and what each contains. For each symptom it says which files to send: stopped early, region reverted after a power-off, wrong values, DVD/EEPROM, per-disc helper, general. The US/UK protocol now saves `.config_dump.bin` per run (`dump-1.bin` …), because it is overwritten every run. `patch_result.txt` is documented for the helper. `USB-README.txt` lists the written files. Also corrected the helper's stick requirements: keep `run.sh` and `bd_region.txt` = `3`, because the helper jar also runs `run.sh` on each disc start. Replaced the build-error FAQ with the messages `build.py` actually prints.
- Tests: target selection 651 checks, pairwise 154, EEPROM 54, offset/write 30, US portability 6, TMO 4, agent scripts 8.

**v5.12 (documentation).** Corrected the warm-up disc instructions. The script runs from a Blu-ray the player can currently play (same region as its setting, or region-free/A+B) that has BD-J. A disc from another region can stop at the region-error screen before its Java starts. On 28 Oct 2026, The Hurt Locker (B locked) at region A did not run the script. Chernobyl (A+B) did, after which The Hurt Locker played. The playback table now marks The Hurt Locker at `2` as tested.

**v5.11 (documentation).** Corrected the DVD region 0 claim. Setting `dvd_region.txt` to `0` writes only the config file, and the firmware reads the DVD region from the hardware EEPROM at boot. A region-0 setting has not been verified to play discs from other regions on these players. v3.2 recorded region 0 failing, the EEPROM copy has never been written on any logged unit, and no DVD playback test exists for any value. The script is unchanged from v5.10. `DVD_EEPROM` is still the only way to write the EEPROM copy, and that path remains unverified. The Blu-ray ambiguity from 26 Oct is also closed. A locked region B disc (The Hurt Locker, Roadshow) refuses at `1` on the AU UB450, so the player has no own-region allowance. The Chernobyl disc that played at `1` must be region-free/A+B. `1` = A only and `2` = B only on both the AU UB450 and the EU UB150. The README now includes a playback examples table for the tested player.

**v5.10.** The DVD EEPROM write is now off by default. It is the only path that writes outside the config file. The device is identified by guessing, and it has never run on real hardware (every v5.9 log stops before it). It now requires an empty `DVD_EEPROM` file on the USB. It is skipped when the config already holds the target, refuses to write when more than one device matches, and skips MTD partitions whose size `/proc/mtd` does not report. The config file write and RESTORE are unchanged.

**v5.9.** Works with the player's actual toolset. The rootfs has no `timeout`, no `od` and no `strings` (checked in the AU V127, UK V127 and US V113 firmware images). Earlier versions therefore silently skipped every EEPROM step (the DVD hardware write never happened on any unit), and `diag.sh` reported blank model and region values. Both scripts now use a kill-after-N-seconds wrapper and `hexdump`, which the player does ship. Reported by a US DP-UB450P user (26 Oct 2026). The US region still reverts at boot, which is a separate, open issue.

**v5.8.** Blu-ray is now a region selector, not "region-free". The default is `BD_TARGET=1` (region A), and an optional `bd_region.txt` on the USB sets 1 (A), 2 (B) or 4 (C). Playback tests on a UB450GN (26 Oct 2026) showed the player treats the byte as a single region code. `1` plays region A, `2` plays region B, and `7` falls back to the player's own region (it did nothing).

- `bd_region.txt` and `dvd_region.txt` are read from the first line. Leading zeros and Windows line endings are accepted. BD values outside 1-6 are rejected before anything is written (0, 7 and above). DVD values are validated 0-6, and an empty file skips the DVD change (previously 7-9 were written unchecked).
- RESTORE now works even when `bd_region.txt` or `dvd_region.txt` is invalid or left over from an older version.
- A run that skips the DVD change now logs `Config write VERIFIED: DVD skipped` instead of a false `MISMATCH`.
- Added the local target-selection tests (`tests/test_targets_pict.sh`, 66 PICT pairwise cases plus 24 seeded cases) and `CONF`/`USB` environment overrides for the test harness.

**v5.7.** Verifies the config write. After writing and syncing, the script reads both region bytes back and logs `Config write VERIFIED` (with the `dd` return code) or `Config write MISMATCH`. This separates a failed write from a value that changes later, which is what happens on some UK and US players.

**v5.6.** Added diagnostic checkpoints. Every key step now syncs a checkpoint to the log on the USB, so if the player kills the script early, the log shows exactly which step it reached. This helps debug players where the region change doesn't take effect. Also clarified that the warm-up disc must use BD-Java (most major studio Blu-rays do, but some boutique labels do not).

**v5.5.** Optimised for speed. Removed the web CLI probe (port 8383 is never available during disc playback, and it was wasting 1-2 seconds on every run). Removed the secondary config file write. The config write now finishes in under a second, so the Blu-ray write is done before the player can kill the script.

**v5.4.** Fixed the script being killed before writing region values. The player's BD-Java runtime can kill the subprocess at any time, so the config file write now happens immediately after backup, before the web CLI probe and EEPROM scan. The Blu-ray write therefore lands even if the script is killed early. Also reduced the curl timeout from 2s to 1s.

**v5.3.** Fixed script hanging on some players during EEPROM/MTD device scanning. All `dd` reads and writes to hardware devices now have a 3-second timeout, so a non-responsive device is skipped instead of blocking forever. Also dumps `/proc/mtd` and the device listing to the log before scanning, so diagnostic data is captured even if a device hangs. `diag.sh` device reads also have timeouts (5 seconds).

**v5.2.** Improved diagnostics: `diag.sh` now runs automatically every time (not just on failure). It collects the model name, firmware version, kernel info, country code, and current DVD/BD/IR region values from both the config file and the player's live settings. The log header now shows the script version and kernel. Verified that AU, UK, CAD, and US firmware all use identical BD-Java classes. `build.py` works with any of them.

**v5.1.** Fixed EEPROM detection on players that expose EEPROM through MTD devices (`/dev/mtd*`) instead of `/dev/eeprom_*`. v5 only searched for `/dev/eeprom_0` and `/dev/eeprom_3`, which don't exist on most UB450 units. The script now scans all MTD partitions (filtered by size < 256KB). It cross-references the value at offset 0x200 against the config file's DVD region and checks the IR region at 0x205 for extra safety. It also dumps the `/dev/` listing and `/proc/mtd` to the log when no EEPROM is found, for easier debugging.

**v5.** DVD region support is back. Analysis of the player's firmware revealed why v3's config-file-only approach failed: the player reads the DVD region from EEPROM at every boot, overwriting the config file value. Blu-ray has no EEPROM copy, which is why it always worked. The script now writes the DVD region directly to EEPROM, and also tries the player's internal command interface first. Added `diag.sh` for collecting EEPROM and config diagnostics on untested models.

**v4.** Removed DVD region support. Writing the DVD region to the config file doesn't actually change DVD playback. The player reads the DVD region from somewhere else. This tool now only unlocks Blu-ray (all regions A+B+C), which is confirmed working. *(Later found not to work as described. `7` falls back to the player's own region. Corrected in v5.8.)*

**v3.4.** Fixed DVD_REGION.txt parsing: comments on later lines were being picked up as the region number. Now only the first line is read.

**v3.3.** Added a DVD_REGION.txt template with the region table and instructions. Both `DVD_REGION` and `DVD_REGION.txt` filenames work.

**v3.2.** DVD region 0 ("region-free") doesn't work on these players. US DVDs and others were rejected. DVD now requires a `DVD_REGION` file on the USB with the region number (1-6) you want. If no file is present, the DVD region is left unchanged and only Blu-ray is unlocked. Blu-ray still gets all regions (A+B+C) as before. *(The A+B+C part was later disproved. See v5.8.)*

**v3.1.** Fixed a bug where the backup was overwritten before checking for RESTORE, so restoring would lose your original region values. Now the restore runs first, and re-running the script won't overwrite an existing backup if the player is already at the target values.

**v3.** Fixed `run.sh` failing on UB450 and UB150 when the player's busybox `od` doesn't support `-v -An -tx1` (it produces no output, so both keys show "not found"). The primary offset detection now uses `strings -t d`, which is confirmed working on the player's busybox. It falls back to `od` hex search (macOS/GNU), then a `dd` byte-scan as a last resort. `read_byte` also has multiple fallbacks (`od` → `hexdump` → `printf`). Tested on a real UB450GN config dump: `strings -t d` returns the correct byte offsets for both region keys.

**v2.** Fixed `run.sh` failing on both UB450 and UB150 with `unexpected key order (BD before DVD)`. The player's busybox `grep -b` reports the byte offset of the line start (always 0 for a binary file), not the match position, so both keys appeared at offset 0. Replaced `grep -boa` with an `od`-based hex search that works on any busybox. Also removed the assumption that the BD key comes after the DVD key in the config file. Added a config file dump to USB (`.config_dump.bin`) for easier debugging on untested models.

> **Disclaimer:**
> - This tool is intended for use on your own player with discs you legally own. It does not bypass copy protection. AACS, BD+, and Cinavia remain fully intact.
> - Region coding controls where a disc can be played, not whether it can be copied. In Australia, circumventing geographic market restrictions on non-game media is permitted under the Copyright Act 1968 (s 10(1)). Laws differ by country. Check your local rules.
> - This software is provided as-is, without warranty. Use at your own risk. Modifying your player's configuration may void your warranty. Always back up your original settings (the script does this automatically).

**[Back to contents](#contents)**

## License

MIT
