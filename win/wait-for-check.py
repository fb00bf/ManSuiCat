"""Wait for one Windows package check, counting queue time from the initial trigger."""
import json
import subprocess
import sys
import time
from datetime import datetime


def wait(run_id):
    deadline = time.time() + 20 * 60
    last = None
    while time.time() < deadline:
        try:
            result = subprocess.check_output(
                ["gh", "run", "view", run_id, "--json", "createdAt,status,conclusion,headSha,url"],
                timeout=min(20, max(.1, deadline - time.time())), text=True)
        except (subprocess.TimeoutExpired, subprocess.CalledProcessError):
            print("无法读取 GitHub 状态，请告知维护者并检查运行记录。", file=sys.stderr)
            return 1
        run = json.loads(result)
        created = datetime.fromisoformat(run["createdAt"].replace("Z", "+00:00"))
        deadline = min(deadline, created.timestamp() + 20 * 60)
        if run["status"] != last:
            last = run["status"]
            print(run["headSha"], run["url"], last, run["conclusion"], flush=True)
        if last == "completed":
            if run["conclusion"] == "success":
                return 0
            print("Windows 检查未通过，请立即告知维护者并附上以上运行链接。", file=sys.stderr)
            return 1
        time.sleep(max(0, min(15, deadline - time.time())))
    print("Windows 验证已达 20 分钟，请立即告知维护者，提供上述提交和链接，"
          "改由 Windows 实机按 docs/packaging.md 验证。", file=sys.stderr)
    return 124


if __name__ == "__main__":
    if len(sys.argv) != 2 or not sys.argv[1].isdigit():
        sys.exit("Usage: python3 win/wait-for-check.py RUN_ID")
    sys.exit(wait(sys.argv[1]))
