# Ideas

Things worth building one day that have no project yet. An idea leaves this list when it gets a
folder of its own, or when it's dropped.

## Openers: find bands by who opened for the ones you love

From 1 October 2026. A band that toured with a favourite of yours is a better guess than most
recommendations.

- **Your top artists:** from Last.fm (`user.getTopArtists`), say the top 10 over the past 12
  months. It needs a free API key and a username, not a login.
- **Who shared the bill:** for each artist, their last 20 shows from setlist.fm, and every other
  act at the same venue on the same date.
- **Leave out the noise:** a bill with more than four acts is usually a festival. An act with
  more Last.fm listeners than your band was probably the headliner.
- **Rank what's left:** one point for each shared show, two more for coming back on another
  tour, three more for opening for another of your favourites.
- **Show it:** a ranked list saying "opened for X, Y times", each with a Spotify search link.
  Bands you've already listened to go in a list of their own.

It was once built as a single Python script with tests on made-up shows, in a repository that no
longer exists, and never run on real listening data. Starting again needs two free keys, from
Last.fm and setlist.fm, kept out of the repository. setlist.fm allows 1,440 requests a day and a
first run makes about 220, so answers are worth saving for a week.
