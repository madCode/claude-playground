"""One-off look at today's daily thread: which threads the listing offers and how each top comment starts."""
import os, sys
from datetime import datetime, timezone
sys.path.insert(0, os.path.dirname(__file__))
import fetch_boards as f

agent = os.environ["REDDIT_USER_AGENT"]
auth = {"Authorization": f"Bearer {f.token(os.environ['REDDIT_CLIENT_ID'], os.environ['REDDIT_CLIENT_SECRET'], agent)}", "User-Agent": agent}
today = datetime.now(timezone.utc).date()
listing = f._request(f"{f.API_BASE}/r/{f.SUBREDDIT}/new?limit=100", auth)["data"]["children"]
print("listing size", len(listing))
for p in listing:
    d = p["data"]
    if f.thread_date(d.get("title") or "") is not None:
        print("THREAD", f.thread_date(d["title"]), d["id"], "stickied" if d.get("stickied") else "", d.get("author"), d.get("num_comments"), repr(d["title"][:90]))
tid = f.pick_threads(listing, {today}).get(today)
print("picked for", today, tid)
if tid:
    for sort, limit in (("top", 15), ("top", 100), ("new", 100)):
        reply = f._request(f"{f.API_BASE}/comments/{tid}?limit={limit}&sort={sort}&depth=1", auth)
        cs = [c["data"] for c in reply[1]["data"]["children"] if c.get("kind") == "t1"]
        print(f"--- sort={sort} limit={limit}: {len(cs)} comments")
        for i, c in enumerate(cs):
            body = c.get("body") or ""
            tag = f.intel_tag(body)
            if tag or "intel" in body.lower()[:400] or i < 5:
                print(i, "TAG" if tag else "   ", tag, c.get("score"), len(body), repr(body[:110]))
