"""One-off: what the reader makes of today's daily thread. Reads only."""
import os, sys
from datetime import datetime, timezone
sys.path.insert(0, os.path.dirname(__file__))
import fetch_boards as f

agent = os.environ["REDDIT_USER_AGENT"]
auth = {"Authorization": f"Bearer {f.token(os.environ['REDDIT_CLIENT_ID'], os.environ['REDDIT_CLIENT_SECRET'], agent)}", "User-Agent": agent}
today = datetime.now(timezone.utc).date()
listing = f._request(f"{f.API_BASE}/r/{f.SUBREDDIT}/new?limit=100", auth)["data"]["children"]
tid = f.pick_threads(listing, {today}).get(today)
reply = f._request(f"{f.API_BASE}/comments/{tid}?limit={f.COMMENT_LIMIT}&sort=top&depth=1", auth)
cs = [c["data"] for c in reply[1]["data"]["children"] if c.get("kind") == "t1"]
for i, c in enumerate(cs):
    b = c.get("body") or ""
    print("COMMENT", i, c.get("id"), "intel:", f.intel_tag(b), "shaped:", f.shaped_tag(b), "blocks:", len(f.BLOCK_HEADING_RE.findall(b)), repr(b[:70]))
for tag, found in f.classes(cs).items():
    print("CLASS", tag, found["comment"], len(found["lines"]), "lines")
    for line in found["lines"][:60]:
        print("  |", line)
