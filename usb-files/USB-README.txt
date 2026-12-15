USB contents: region switch v1.20
=================================

Factory limitation: the player stores one Blu-ray region code at a time
(1 = A, 2 = B, 4 = C). A locked disc compares the player's region register
with its own region. Discs differ in how strictly they check.

Temporary region (Methods 1 and 2): the region the helper sets is in memory
only. Unplugging the player resets it, and the player starts again in its own
region. The only stored change is the Blu-ray region byte at 3, written by
run.sh.

WAYS TO USE THIS STICK

  Automatic (Method 1, recommended, tested 8 Dec 2026): the stick stays in
  the player. BDJ.jar (BDJ-auto.jar) reads the playing disc's own region
  check and sets the player to the region the disc accepts. No per-disc
  value. Tested: Jigsaw (A), The Hurt Locker (B), Wall-E Criterion (A),
  Before Sunrise Criterion (A) and Chernobyl (A+B), one stick, no settings
  change. See AUTOMATIC below. The two Criterion discs start very slowly.
  The screen stays black for about 30 seconds before the menu or movie.
  Wait, and do not power-cycle.

  Per-disc value (Method 2, folded into the same jar): the same jar uses
  psr20_value.txt (1/2/4) when the scanner does not recognise a disc. See
  PER-DISC REGION below.

  HDMV-only discs (new in v1.20, no Java): a disc with no BDMV/JAR
  cannot start the helper. Use acfg_region.txt (1/2/4) with a BD-J warm-up
  disc. The helper sets the session region, then the HDMV disc plays. The
  stored config is unchanged. Unplugging the player resets it. See HDMV-ONLY DISCS
  below.

  Region switch (Method 3, simple): set bd_region.txt to 1, 2 or 4, run this
  stick once, then unplug the player at the wall and remove the stick. The
  player keeps that region and needs no stick while watching.
  WARNING: this changes the player. Unlike the automatic and per-disc
  methods, it writes the player's stored region. A wrong or interrupted
  write can leave it on the wrong region or unable to start. The original
  bytes are backed up on this stick (.config_backup.txt, .bd_backup.bin,
  .dvd_backup.bin). An empty RESTORE file on the stick, run once, puts them
  back (not tested on every model). Only use it on a player you can afford
  to lose.
  Every change, including RESTORE, needs a warm-up disc that plays in the
  region the player is set to now. Without one the player can stay stuck on
  it.

AUTOMATIC (both regions, stick stays in)
----------------------------------------
Stick files: BDJ.jar = BDJ-auto.jar, run.sh, BDJ_DEBUG, auto_scan.txt and
auto_enable.txt (both empty). The helper scans the disc's BDMV/JAR classes
about 10 seconds after the disc's Java starts, finds the region constants
the disc's own check uses, sets PSR 20 to one of them, then restores the
player's own interface so disc menus keep working. It logs the result to
auto_region.txt on the stick (MODE=, SET=, RESTORED=).

If the scanner does not recognise a disc, the helper uses the first line of
psr20_value.txt (default 1). Without auto_scan.txt and without
psr20_value.txt it only loads and logs MODE=load-only. That is a safe check.

PER-DISC REGION (Method 2, folded into the auto jar)
----------------------------------------------------
With the config byte at 3 the player starts a disc of either region. The
helper scans the disc about 10 seconds after its Java starts. If the scan
finds no region it uses the first line of psr20_value.txt. Either way it
then puts the player's own interface back, so disc menus keep working.

HDMV-ONLY DISCS (no Java)
-------------------------
Discs that use the HDMV menu system (no Java) cannot start the helper:
there is no BDMV/JAR folder. New in v1.20: the helper writes
the player's in-memory region image from a BD-J warm-up disc, so the next disc
start reports that region natively. Put acfg_region.txt on the stick with the
target region on line 1: 1 = A, 2 = B, 4 = C. The shipped file is 1. Keep
bd_region.txt at 3 and dvd_region.txt empty. Do not add acfg_probe.txt (the
read-only diagnostic).

1. Unplug the player at the wall, insert the stick, power on. Press Return if
   the USB media menu appears. Wait for the home screen, then 15 more seconds.
2. Insert a warm-up disc (its own region, or A+B). It does not need to be the
   target region. Wait for its menu plus 10 seconds.
3. auto_region.txt should show MODE=acfg-write, ACFG_BEFORE=, ACFG_AFTER=1
   (or 2/4) and RESTORED=. The current disc's register is not changed.
4. Without powering off, eject it and insert the HDMV disc. It should play.
5. Turning the player off or unplugging it returns it to its stored region.
   The next session needs a warm-up disc again.

Confirmed 14 Dec 2026 on a tester's AU UB450GN (firmware 1.27): Kino Lorber's
Ilsa (HDMV-only, no BDMV/JAR) and Scream Factory's Ghost Story (BD-J) both
played with this stick and the warm-up steps. On 15 Dec 2026 the same tester
reported six more region A discs playing with v1.20: Five Card Stud and
Charley One-Eye (Vinegar Syndrome, HDMV-only), They Call Her Death (Yellow
Veil Pictures, HDMV-only), A Fistful of Dynamite (Kino Lorber, HDMV-only),
Death Squad (Mondo Macabro, BD-J) and The Psychic (Severin Films, HDMV-only).
All six show the region lock screen without v1.20.

If the HDMV disc still shows the region message, send auto_region.txt,
region_log.txt and the exact message. Do not switch to Method 3. Method 3
also plays HDMV discs, but it stores the region and needs a region A or A+B
BD-J disc to switch back.

Examples: Sony's 2005 Charlie's Angels: Full Throttle test disc (HDMV, never
sold), Fox's 2006 wave
(Fantastic Four, Kingdom of Heaven, Kiss of the Dragon, The Transporter),
Warner rental discs, many small/European BD-Rs. Newer discs from smaller
labels (some Kino Lorber and Scream Factory) can lack Java too, so the release
year does not tell you. Check a disc on a computer: BDMV/JAR present means
BD-J. No JAR means HDMV-only. Kino Lorber's Ilsa has no JAR and is HDMV-only.
Scream Factory's Ghost Story has BD-J. The tester confirmed no JAR on Five
Card Stud, Charley One-Eye, They Call Her Death, A Fistful of Dynamite and
The Psychic too. Mondo Macabro's Death Squad has BD-J.

THE ONE RULE: after a power-on, start with a warm-up disc. A warm-up disc is
a BD-J disc the player can play without the helper: a region-free / A+B disc,
or any disc from the player's own region. Locked discs are fine.
Chernobyl (A+B) is what we use. A disc checks the region in its first seconds,
before the helper runs. After the warm-up disc, the tested BD-J discs of either
region played in that session, with working menus. Discs without Java need the
HDMV-only mode above. The v1.20 HDMV-only mode was confirmed with Kino
Lorber's Ilsa (HDMV-only) on a tester's AU UB450GN. With the BD-J helper,
Jigsaw (locked A) played as the next disc.

Values:
  1 = region A. It also plays the tested lax region B disc.
  2 = region B for strict B discs. The tested B disc also plays at 1.
  4 = region C (not tested)
  7 = plays lax B discs only. A strict A disc refuses it.
Never use a value above 7: 255 turned the picture off on the tested player.

The first run must leave the config byte at 3 (bd_region.txt = 3), and
bd_region.txt must stay on the stick: the helper also runs run.sh when a disc
starts, and without that file the run falls back to writing 1.

Steps:
1. Eject the disc.
2. Pull the USB out of the player.
3. On a computer, set the first line of psr20_value.txt. Save.
4. Eject the USB from the computer, put it back in the player.
5. Unplug the player at the wall, then power on with the stick in.
6. Wait for the home screen, then wait about 15 seconds more.
7. Insert a warm-up disc (A+B, or a disc of the player's own region, locked is
   fine). The helper sets the region register about 10 seconds after its Java
   starts.
8. Without powering off, eject it and insert the disc you want to watch.
   The tested BD-J discs of either region played, and their menus worked.
Keep the USB in the player while watching.

Started 30 Oct 2026: a disc menu that had stopped responding to the remote
was caused by the helper leaving its replacement interface in place. The
helper now restores the player's own interface immediately. Verified with
Chernobyl (A+B), Jigsaw (locked A) and The Hurt Locker (locked B) in one
session. auto_region.txt records it: "RESTORED=".

auto_region.txt is written when a disc's Java starts the helper: the region
before the change and the one wanted ("NOW=", "WANT="), the region read back
("SET="), the interface search ("passing=") and the restore ("RESTORED=").
The next disc may not start the helper again. If a disc is
refused, send that file together with psr20_value.txt.

This applies to Blu-ray only. DVDs switch differently:
1. Set dvd_region.txt (0=free, 1=US, 2=Europe, 3=SE Asia, 4=Australia,
   5=Russia/India, 6=China) and put this USB in the player.
2. Insert a warm-up disc (a Blu-ray with BD-J that the player can play). A DVD
   cannot run run.sh. Wait ~30 s for "Config write VERIFIED".
3. Unplug the player at the wall, power on, insert the DVD.

BDJ-auto.jar        The current helper (Methods 1 and 2 and the HDMV-only
                    mode). Copy it to the stick as BDJ.jar. It is the only
                    jar the stick needs. BDJ-region-helper.jar is the older
                    per-disc-only jar from October - do not use it with this
                    guide.
run.sh              Release script. Writes bd_region.txt to the Blu-ray byte and
                    dvd_region.txt to the DVD byte, verifies, then logs.
bd_region.txt       First line: 1 = Region A, 2 = Region B, 4 = Region C.
                    3 is written as-is. The player then treats it as its own
                    region, which is what the per-disc hook above needs.
psr20_value.txt     Per-disc region for the hook above (1, 2, 4 or 7, ships
                    with 1).
                    Read when a disc starts. No restart needed.
acfg_region.txt     HDMV-only mode (new in v1.20): first line 1 = A, 2 = B,
                    4 = C. Put it on the stick with a BD-J warm-up disc.
                    When present, the helper writes the in-memory region image
                    and skips the BD-J scan and PSR 20 set. Remove it for
                    normal BD-J use. Do not add acfg_probe.txt.
dvd_region.txt      First line: 0 = region-free, 1 = US, 2 = Europe, 3 = SE Asia,
                    4 = Australia, 5 = Russia/India, 6 = China.
                    Default: 1 (US). Make the file empty to skip the DVD
                    change and leave the DVD byte alone.
DVD_EEPROM          Optional, advanced. An empty file that enables the hardware
                    EEPROM DVD write. Leave it out: the config file write is the
                    tested path, and the EEPROM write is unverified. The script
                    writes the EEPROM only when this file is present, the config
                    value differs from the target, and exactly one device matches.
diag.sh             Read-only diagnostics. Copy over run.sh to run it.
run.validation.sh   Old read/write tester used for the Oct 2026 tests. Its logs
                    are validation_log_*.txt and config_run*.bin.
run.v5.7.sh         Previous release. It writes BD=7, which does nothing on a
                    region B player (7 falls back to the player's own region).
VALIDATION-old.txt  The Oct 2026 test protocol (historical).

How to run the region switch
----------------------------
1. Unplug the player's power cord (or switch the socket off). Do not use the remote.
2. Plug the USB into the player, plug the player back in and turn it on.
3. Wait for the home screen, then wait about 15 seconds more, then insert a
   warm-up disc: a Blu-ray with BD-J that the player can currently play,
   either its current region or a region-free/A+B disc. Let the disc menu load.
   If only the player's
   home screen appears, press Top Menu. A disc from another region may show a
   region message and never start its Java, so the script does not run from
   that screen.
4. Wait about 30 seconds.
5. Unplug the player's power cord (or switch the socket off). Do not use the remote.
6. Remove the USB, plug the player back in, turn it on, and test a US disc.

Files the tool writes here
--------------------------
region_log.txt              Full log of the last run. Replaced every run.
REGION_FREE_OK.txt          The script reached the end. Can be missing on success.
REGION_FREE_FAILED.txt      Why it stopped (config file not found, BD region
                            key not found, value offset out of range,
                            invalid BD region, ...).
.config_dump.bin            Copy of the player's config file from that run.
.config_backup.txt          Config file before the first write. First run only.
.bd_backup.bin .dvd_backup.bin .bd_offset.txt .dvd_offset.txt
                            Original bytes and offsets. First run only.
.eeprom_dvd_backup.bin .eeprom_device.txt
                            EEPROM copy and device path, only when DVD_EEPROM
                            is used.
diag_output/                From diag.sh: diag_log.txt, config file copies,
                            device dumps (*.bin), strace_bdpprog.txt.
auto_region.txt             From the helper on each disc start: MODE=, SET=,
                            RESTORED= and the detected REGIONS= for BD-J.
                            MODE=acfg-write, ACFG_BEFORE=, ACFG_AFTER= for
                            the HDMV-only mode.
patch_result.txt            From the old per-disc-only helper (October).

Files starting with a dot are hidden in Finder on a Mac: press Cmd+Shift+.
To ask for help, send region_log.txt and .config_dump.bin, plus the file that
matches the problem, and your model and firmware version. Full table:
https://github.com/hemmachat/ub450-region-switch#something-not-working-send-us-these-files

Check the disc has BD-J on a computer
-------------------------------------
Open the disc and look for BDMV/JAR/ containing one or more .jar files. If the
JAR folder is missing or empty, the disc cannot start the script. MakeMKV or
any Blu-ray disc tool shows the same folders if you have no drive.

To go back to Region B later: set the first line of bd_region.txt to 2 and run once more.
The first line of each file is what the next run writes. Change it on the computer
before running.
