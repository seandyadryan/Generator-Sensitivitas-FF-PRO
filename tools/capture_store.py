"""Capture the running Android app and smoke-test the release flows on an emulator."""

import argparse
import re
import shutil
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.deploydulupulangnanti.sensiffpro"
ROOT = Path(__file__).resolve().parents[1]
CAPTURE = ROOT / ".capture"

PHONE = (1080, 2208, 420)
DISPLAYS = {
    "tablet7": (1440, 1080, 235),
    "tablet10": (1920, 1200, 260),
    "desktop": (1920, 1080, 200),
    "fold-square": (1600, 1600, 320),
    "fold-wide": (1920, 1440, 280),
    "fold-cover": (1200, 1920, 340),
}


class Emulator:
    def __init__(self, adb, serial):
        if not serial.startswith("emulator-"):
            raise ValueError("Capture requires a dedicated Android emulator")
        self.command = [adb, "-s", serial]

    def run(self, *args):
        try:
            return subprocess.check_output([*self.command, *args], stderr=subprocess.STDOUT, timeout=45)
        except subprocess.CalledProcessError as error:
            print(error.output.decode("utf-8", errors="replace"), flush=True)
            raise

    def shell(self, *args):
        return self.run("shell", *map(str, args)).decode("utf-8").strip()

    def layout(self):
        # Wait on the Android accessibility tree instead of guessing tap coordinates.
        for attempt in range(4):
            try:
                dump_file = "/sdcard/sensi-qa.xml"
                self.shell("uiautomator", "dump", dump_file)
                xml = self.run("exec-out", "cat", dump_file)
                return ET.fromstring(xml)
            except (subprocess.CalledProcessError, ET.ParseError):
                if attempt == 3:
                    raise
                time.sleep(.6)

    def find(self, label, exact=True, layout=None):
        if layout is None:
            layout = self.layout()
        for node in layout.iter("node"):
            content = (node.get("text", ""), node.get("content-desc", ""), node.get("hint", ""))
            if label in content or (not exact and any(label in value for value in content)):
                return node
        return None

    def tap(self, label, exact=True):
        self.shell("input", "tap", *self.center(label, exact))
        time.sleep(.4)

    def center(self, label, exact=True, layout=None):
        node = self.find(label, exact, layout)
        if node is None:
            raise AssertionError(f"Could not find “{label}” on screen")
        left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
        return (left + right) // 2, (top + bottom) // 2

    def require(self, label):
        if self.find(label) is None:
            raise AssertionError(f"Expected to see “{label}” on screen")

    def wait_for(self, label):
        for _ in range(3):
            layout = self.layout()
            if self.find(label, layout=layout) is not None:
                return layout
            time.sleep(.8)
        raise AssertionError(f"“{label}” did not appear after the screen changed")

    def start(self):
        self.shell("am", "start", "-W", "-n", f"{PACKAGE}/.MainActivity")
        time.sleep(.55)

    def reset_app(self):
        self.shell("am", "force-stop", PACKAGE)
        self.start()

    def setup(self, display):
        width, height, density = display
        demo = "am broadcast --async -a com.android.systemui.demo -e command"
        self.shell("\n".join([
            "settings put system accelerometer_rotation 0",
            "settings put system user_rotation 0",
            f"wm size {width}x{height}",
            f"wm density {density}",
            "settings put global window_animation_scale 0",
            "settings put global transition_animation_scale 0",
            "settings put global animator_duration_scale 0",
            "settings put system screen_off_timeout 1800000",
            "settings put global sysui_demo_allowed 1",
            f"{demo} enter",
            f"{demo} clock -e hhmm 1008",
            f"{demo} battery -e level 100 -e plugged false",
            f"{demo} network -e wifi show -e level 4 -e mobile show -e datatype none",
            f"{demo} notifications -e visible false",
            "input keyevent KEYCODE_WAKEUP",
            "wm dismiss-keyguard",
        ]))
        self.reset_app()

    def photo(self, name, display_id=None):
        display = ["-d", display_id] if display_id else []
        png = self.run("exec-out", "screencap", *display, "-p")
        if not png.startswith(b"\x89PNG"):
            raise OSError("Android screencap did not produce PNG")
        target = CAPTURE / f"{name}.png"
        target.write_bytes(png)
        print(target.name, flush=True)


def save_profile(device, name):
    device.tap("Save profile")
    layout = device.layout()
    field = next(
        (node for node in layout.iter("node") if node.get("class") == "android.widget.EditText"), None
    )
    if field is None:
        raise AssertionError("Save profile dialog did not open")
    left, top, right, bottom = map(int, re.findall(r"\d+", field.get("bounds")))
    device.shell("input", "tap", (left + right) // 2, (top + bottom) // 2)
    time.sleep(.8)
    device.shell("input", "text", name.replace(" ", "%s"))
    device.tap("Save")
    time.sleep(2.6)


def phone(device, verify):
    device.setup(PHONE)
    if verify:
        device.shell("pm", "clear", PACKAGE)
        device.start()
    device.wait_for("Generate sensitivity")
    device.photo("phone-tune")
    device.tap("Generate sensitivity")
    device.require("172")
    device.require("61")
    device.photo("phone-result")

    if verify:
        device.tap("General")
        device.tap("Increase")
        device.tap("Apply")
        device.require("173")
        save_profile(device, "Ranked setup")
        device.reset_app()
        device.tap("Profiles")
        device.tap("Ranked setup")
        device.require("173")
        device.tap("Edit inputs")
        device.tap("0–100")
        device.tap("Generate sensitivity")
        device.require("86")
        device.tap("Profiles")
        device.tap("Steady scope")
        device.require("81")
        device.tap("Profiles")
        device.tap("Delete Ranked setup")
        device.tap("Delete")
        if device.find("Ranked setup") is not None:
            raise AssertionError("Deleted profile is still listed")
        device.reset_app()
        device.tap("Generate sensitivity")

    device.tap("Profiles")
    if device.find("Ranked setup") is None:
        device.tap("Tune")
        save_profile(device, "Ranked setup")
        device.tap("Edit inputs")
        device.tap("Close range", exact=False)
        device.tap("Generate sensitivity")
        save_profile(device, "Quick-match setup")
        device.tap("Profiles")
    device.photo("phone-profiles")
    device.tap("Guide")
    device.wait_for("Tuning guide")
    device.photo("phone-guide")


def wide(device, family):
    display_id = None
    if family.startswith("fold"):
        device.shell("settings", "put", "system", "fold_lock_behavior_setting", "stay_awake_on_fold_key")
        device.run("emu", "unfold")
        display_ids = re.findall(r"Display (\d+)", device.shell("dumpsys", "SurfaceFlinger", "--display-id"))
        if family == "fold-cover" and len(display_ids) > 1:
            device.run("emu", "fold")
            display_id = display_ids[1]
        elif family == "fold-cover":
            # Older foldable AVDs use a single capture surface. Set the guest posture on that surface.
            states = device.shell("cmd", "device_state", "print-states")
            closed = re.search(r"identifier=(\d+), name='CLOSED'", states)
            if closed:
                device.shell("cmd", "device_state", "state", closed[1])
        time.sleep(2)
    device.setup(DISPLAYS[family])
    if family.startswith("fold"):
        layout = device.wait_for("Generate sensitivity")
        device.shell("input", "tap", *device.center("Generate sensitivity", layout=layout))
        device.wait_for("172")
        device.photo(family, display_id=display_id)
        return
    layout = device.wait_for("Generate sensitivity")
    device.photo(f"{family}-tune")
    close_range = device.center("Close range", exact=False, layout=layout)
    generate = device.center("Generate sensitivity", layout=layout)
    profiles = device.center("Profiles", layout=layout)
    guide = device.center("Guide", layout=layout)
    device.shell("input", "tap", *close_range)
    device.shell("input", "tap", *generate)
    device.wait_for("186")
    device.photo(f"{family}-result")
    device.shell("input", "tap", *profiles)
    device.wait_for("Saved on this device")
    device.photo(f"{family}-profiles")
    device.shell("input", "tap", *guide)
    device.wait_for("Tuning guide")
    device.photo(f"{family}-guide")


def video(device):
    device.setup(PHONE)
    layout = device.layout()
    screen_size = device.center("Large", layout=layout)
    close_range = device.center("Close range", exact=False, layout=layout)
    generate = device.center("Generate sensitivity", layout=layout)
    profiles = device.center("Profiles", layout=layout)
    guide = device.center("Guide", layout=layout)

    recording = f"/data/local/tmp/sensi-promo-{int(time.time())}.mp4"
    arguments = [
        *device.command, "shell", "screenrecord", "--size", "540x1104",
        "--bit-rate", "4000000", "--time-limit", "26", recording,
    ]
    with subprocess.Popen(arguments, stdout=subprocess.PIPE, stderr=subprocess.STDOUT) as process:
        start = time.monotonic()
        for at, point in [
            (2.8, screen_size), (4.7, close_range), (6.7, generate), (16.7, profiles), (21.2, guide),
        ]:
            time.sleep(max(0, start + at - time.monotonic()))
            if process.poll() is not None:
                break
            device.shell("input", "tap", *point)
        output, _ = process.communicate(timeout=15)
        if process.returncode:
            raise RuntimeError(output.decode("utf-8", errors="replace"))
    print(device.run("pull", recording, str(CAPTURE / "phone-walkthrough.mp4")).decode("utf-8").strip())
    device.shell("rm", recording)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("family", choices=["phone", "video", *DISPLAYS])
    parser.add_argument("--serial", required=True)
    parser.add_argument("--adb", default=shutil.which("adb") or "adb")
    parser.add_argument("--install", type=Path)
    parser.add_argument("--verify", action="store_true", help="clear app state and test the phone flows")
    options = parser.parse_args()
    CAPTURE.mkdir(exist_ok=True)
    device = Emulator(options.adb, options.serial)
    if options.install:
        print(device.run("install", "-r", str(options.install.resolve())).decode("utf-8").strip())
    if options.family == "phone":
        phone(device, options.verify)
    elif options.family == "video":
        video(device)
    else:
        wide(device, options.family)


if __name__ == "__main__":
    main()
