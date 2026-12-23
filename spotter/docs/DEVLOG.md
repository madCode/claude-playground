# Devlog

What each cycle shipped, what its review caught, and what got in the way. Newest first.

## Status

- **Work started again on 23 November**, in chat with madCode, after the run closed that
  morning. Nothing is scheduled.
- **The finding that matters most:** on realistic boards Spotter is mostly silent. An invented
  lifter working through the board corpus got a number on 110 of 361 weighted rows, because a
  reworded repeat ("floor pullover" after "pullover") was treated as new. The first fix is
  in (128 of 361); the rest needs factors from madCode (BACKLOG, step 5).
- **Built:** steps 1 to 4 in full. Step 5 has shared weights for wordings that don't change the
  weight. Step
  6 has the Progress card, the advice counts and the read-only list of unknown words.
- **Built from madCode's answers today:** count buttons for a range, shared weights, the Epley
  "try" offer, the eight-week limit, and four fixes to the instructions. Sharing a board waits
  on what it should send.
- **Waiting on you:** how sorting a word should work; and with the phone (DEVICE.md), choose a
  backup folder, import your history file, and the hand checks.
- **Not started:** step 7, the Garmin watch.

## Wednesday 23 December 2026

### A timed set counts six seconds a rep
- **Why:** madCode: three seconds a rep "sound too low", then "Let's assume 6 seconds per
  rep". Trials don't settle it: people left alone take about three seconds, prescribed
  tempos run four to six, and a timed block's clock also counts the set-up and a breath.
- **Shipped:** six. A minute is ten reps' weight, thirty seconds five. Fewer reps than the
  lift was logged at never raise the number, so a short timed set usually shows what was
  last lifted, and says it is held there. No number under 18 seconds or past about three
  minutes.
- **From the review:** a kettlebell's 26 came through that cap as a bare 26, not the
  dumbbell under it; after a twinge the row kept a sum naming a heavier number. Both fixed.
- **Left:** "2.5 min of …" isn't read as a time at all, which is the board reader's and
  older than this.

## Monday 21 December 2026

### The drills of a themed week are read
- **Why:** madCode's phone listed words Spotter didn't know from the week's boards: "front
  and back hops", "heisman (C)", "lateral hop squat with floor taps (B)", "coach choice core
  exercise", "alt cross body raise", "high knees".
- **Shipped:** the drills are in the list as moves with nothing held; a letter in brackets
  at an exercise line's end is the coach's label for a drill and is dropped; "with floor
  taps" after a drill is filler; a "cross body raise" is a front raise and takes its
  number; "high knees" is a knee drive, as madCode had told the phone.
- **From the review:** a bare "raise" is not read (the corpus has an "l-raise" that is
  half a lateral raise), and a heading keeps its letter, since rows are filed under it.
- **Left:** "The rest period per round (rounds 1 to 6)", a line of someone's note inside
  the post, still reads as an exercise it isn't sure of. It needs the feed to drop quoted
  blocks, not a word.

### A part that only comes along takes the lift's number
- **Why:** a row had no number when one part of its combo had none: a goblet lunge "with
  torso rotation", a chest press "with leg extension", a sit-up "to stand to shoulder
  press". The twist and the leg aren't lifts with a weight of their own.
- **Shipped:** "torso rotation", "leg extension" and "sit-up to stand" join "stand": in a
  combo they hold what the other part holds. A twist or a leg held out starts the row at
  0.8 of the lift (nothing measured: the lighter guess), and the row says so.
- **From the review:** a twist under a leg's lift names one dumbbell, since a pair at the
  sides can't be twisted with (a press keeps its pair); a leg held out under a leg's own
  lift (a bridge, a squat) gets no number,
  being that lift on one leg; a part that names a bell of its own isn't read past.
- **Left without a number, on purpose:** a combo whose second part is a real lift with no
  history ("lateral lunge to single arm upright row"): the lunge's weight would run heavy.
- **Not found:** why "alt close grip chest press (explosive)" once had no number. With a
  chest press logged it gets one on this code.

### A timed set gets an estimate from the reps its time holds
- **Why:** "30 sec of bicep curls" had no number, though the sheet knew the curl. madCode: "for timing I wonder if there's an
  estimated rep range we can aim for?"
- **Shipped:** about three seconds a rep: thirty seconds is ten reps' weight, marked as an
  estimate. Over twelve reps, twelve reps' weight less a dumbbell for every eight reps
  more; over thirty reps, and for a carry, no number. No earned step up. Logged once, the
  timed row keeps what was held.
- **Left, from the review:** a timed row logged once lends its weight to every other
  length of the same set, as it did before this; an estimate would now disagree with it
  for a much longer set. What was held still beats a guess.
- **Not measured:** the three seconds is a round guess, and the invented history has no
  timed row with a weight lifted to grade it against (13 such rows gain a number).

### A range is weighed at its middle
- **Why:** madCode sent the backup folder's files for seven classes. Where the sheet had a
  number it ran light far more often than heavy, and on "6 - 10" rows most of all: the
  weight was converted to what could be done for ten, while the sets were done near six.
  madCode: "maybe convert for the middle of the range?"
- **Shipped:** a range's reps are its middle, rounded down, wherever a weight is converted
  or one rep count's history is told from another's. Clean is still the range's top. The
  Progress card still says "for 10" of a session that reached the top of "8 - 10".
- **Review caught:** a weight done for six of "6 - 10" is handed on unchanged to a plain
  "8 x" row, a few percent heavy by the sums. Converting it was tried and undone: on this
  rack it costs a whole dumbbell, and the replay then sat further from what was lifted on
  11 rows against 6 closer. A twinge is the exception kept: what twinged at six is stepped
  down for a row asking eight. A combo's cap no longer converts a part's weight on the same
  range.
- **Known, and left:** two clean sessions at "8 x" now count toward a step up on "6 - 10"
  too, since both are eight; and a weight done at the top of a wide range converts a little
  higher for a much lower one ("3 - 5").
- **Yardstick:** on the invented history 31 rows change, 17 closer to what was lifted and 4
  further; rows under what was lifted fall from 105 to 91, rows over rise from 8 to 9.

## Saturday 12 December 2026

### A class already begun gets its board fetched, and the feed reads a board that never says "intel"
- **Why:** on a themed day the board comments were titled for the theme and nothing said
  "intel", so the feed had no board and Spotter said "no board posted yet" until after
  madCode's class. Once the feed was fixed (#332), the app said "no class booked": a class
  that has begun was only ever shown with a board already kept on the phone, and this one
  never had been.
- **Shipped (feed, #332):** a comment with three block headings written as headings, over a
  list of lines, fills a class no "intel" comment claimed; another format's or another day's
  board doesn't.
- **Shipped (app):** a class begun in the last two days whose board wasn't kept has it
  fetched, after today's sheet so nothing waits on it. If the day had looked quiet and the
  app had gone to History, it comes back to Today for the class, unless something was tapped.

## Saturday 5 December 2026

### A class can be shared as text
- **Why:** madCode: "we need some kind of better feedback loop", where whoever looks after
  the app gets the full board, what was read, what was suggested, the history behind it and
  what was logged. Until now that came as screenshots, one screen at a time.
- **Shipped:** "Share this class" under the sheet: all of that as plain text, through
  Android's share sheet. A "readings only" kind without numbers was started and dropped:
  madCode sends it to a private chat, so one button is enough.
- **Review caught:** a board line with a line break in it could pass for a row of the text
  ("logged: …"), and one long enough could make the text too big for Android to hand over,
  crashing the tap: every line is now one plain line of bounded length, the whole is capped,
  and a refused share says so. A class of the same day that the number rests on was left
  out of "before". A class couldn't be shared once the next had taken the sheet: "Share" now
  sits beside "Change the log for …".
- **Second look caught:** the cleaning was piece by piece and missed three ways in: the
  feed's own name for a borrowed class, block headings, and Unicode's line and paragraph
  separators. Every line of the text now goes through one cleaner. "Before" listed a later
  class of the same day as though the number rested on it: same-day classes are now listed
  apart and labelled. An earlier class not yet logged couldn't be shared.
- **Also settled** (madCode): a session reading these to give feedback may read the private
  gym-data repository. The earlier "never from cycles" was to keep Spotter's build apart
  from Carry's structure, which no longer applies.
- **Next:** the same text written to the backup folder at each save, so a synced folder can
  carry it to a private repository with no taps and no token in the app.

### A bench tap squat is the squat, and a curl "to stand" is the curl
- **Why:** madCode's sheet showed "new: go light" on "bench tap front squat" and on "seated
  hammer curl to stand" (with "no number for the stand yet"), beside a seated hammer curl
  that had its number. Both are the same exercise with a minor tweak.
- **Cause:** the list files "tap squat" and "tap front squat" as movements of their own, so
  nothing linked them to the squat; and "stand" was a part that wanted a weight, so a combo
  ending in it waited for a number that standing up will never have.
- **Shipped:** the tapped squats and their plain lifts lend each other their weight; the
  bench in "bench tap" isn't a tweak. A front squat starts at 0.8 of the squat (nothing
  measured: the lighter guess) and lends its own back as a floor. "Stand" holds nothing, so
  the combo takes the other part's number.
- **Review caught:** "shoulder press to stand", never done, took the step up the press had
  earned: a weight lifted in no form. A new combo now takes no more than its part was last
  lifted at, which also holds "deadlift to push-up" and the like a step lower than before.
  A line naming the dumbbell ("dumbbell hammer curl to stand") still had no number.
- **Second look caught:** a line where standing up is the only part that could hold a
  weight crashed the sheet; the cap let 35 lifted for six stand for eight; and it put a
  weight off the rack on the sheet. All three fixed, with their cases in the test.
- **Yardstick:** 236 of 361 weighted rows with a number on the invented history, from 228.
  Every new number is at or under what was lifted.

## Wednesday 2 December 2026

### Rows keep their place as they are ticked
- **Why:** the last finding of the UI pass. A tick added "Felt easy", "Clear" and a
  "Logged:" line, so every row below moved down as a class was ticked off. madCode, shown a
  mock-up: yes, with the logged weight in bold on the right, and a rack that closes itself
  when the next row is touched. (Relayed by another session; merged once confirmed here.)
- **Shipped:** a tick adds no line; what was logged shows in bold where the sheet's number
  was; a second tap takes the tick back, in place of "Clear"; "Felt easy" has its room kept;
  narrower pills, so the three share a line. One rack open at a time.
- **Review caught:** with one rack at a time, a rack closing above the row just tapped
  threw that row off the top of a short phone, and the next tap landed on another row: the
  page now scrolls back by the rack's height. The tick tapped with its own rack open
  deleted the row; it closes the rack and keeps the log. "Felt easy" said of a push-up
  showed nowhere once closed. A sheet hint that wraps ("try 15 if set 1 felt easy") gave
  its lines back on a tick; its room is kept.
- **Left:** a second tap drops "felt easy" and the count with the tick, and on a saved class
  removes the row on Save: it is what was asked for, and re-ticking is the way back. A
  weight typed but not set is lost when another row is touched. A row that asks the count
  grows by the question.
- **Not built** (madCode): "All as listed".

## Sunday 29 November 2026

### The rack comes into view when it opens
- **Why:** from the same UI pass. "Changed" on a row low on the screen opened the rack off
  its bottom, so the next move was a swipe to find it.
- **Shipped:** the tap that opens the rack scrolls the row into view, rack, reps and flags.
- **Review caught:** on a short phone the rack alone was brought to the top, pushing the
  row's name and the button just tapped off the screen. The whole row is brought into view,
  so they stay and the rack runs off the bottom.

### Save stays in reach, and leaving the log keeps it
- **Why:** from the same UI pass. Save was under the last row, so a twelve-row class meant
  four swipes to reach it; and Cancel, or the phone's Back (which left the app), threw the
  log away without a word.
- **Shipped:** a bar above the tabs with Save, "5 of 12 logged" and "Close". Close and Back
  go to the sheet and keep what was entered; the sheet says "Continue logging" with
  "Discard" beside it. A save shows the sheet from its top, where the logged lines are.
- **Review caught:** with an earlier class and today's both to log, opening one's log
  threw away what was kept for the other; and a log opened and closed untouched looked
  begun once the board or the saved log changed under it. Each class now keeps its own, and
  "begun" is judged against what the log held when it was opened. The count wrapped to
  four lines at the largest text on a narrow phone, and the keyboard stayed over Save after
  a typed weight.
- **Not built:** "All as listed". It would tick rows that were skipped, and the rule so far
  is that an untouched row wasn't done: madCode's call.

### The Log screen's pills say what is logged
- **Why:** a fresh reviewer walked every screen (madCode: "make sure all the clicking is
  streamlined and all the UI elements are visible when it makes sense"). On the Log screen:
  "Changed" was filled when the rack was open, not when the row was changed; "No weight" and
  "Other weight" could both be filled; a flag turning on grew a tick and pushed its
  neighbours onto another line; a typed kettlebell was asked "One dumbbell or two?"; a row
  with nothing to tick offered only "Changed".
- **Shipped:** every pill is filled by what is logged. A flag keeps room for its tick. "Other
  weight" puts the keyboard up. A weight the rack doesn't list is asked "One weight or two?".
  A row with no number says "Pick weight". A row with no weight says "If you held a
  dumbbell".
- **Left:** "✓ as listed" tapped after "Easier version" still drops the flag: it means "as
  listed after all". The rest of the pass (Save in reach, Back keeping the draft, steadier
  rows) comes in its own PRs.

### "Changed" shows the flags at once, and any row can be done with no weight
- **Why:** madCode: on a push-up, "Changed" showed only the weight keys; "easier version"
  appeared only after tapping other things. The flags were shown once something was logged
  for the row, and on a row with no weight nothing is until it is ticked or a weight picked.
- **Shipped:** "Changed" shows the reps and the flags at once on every row. Said before a
  weight is picked, a flag is said of the row as listed; where the sheet lists no weight,
  of the row done with nothing held. A weight picked after keeps it.
- **Also** (madCode: "I should have the option to say I did bodyweight for an exercise"):
  "No weight" beside "Other weight", on any row. A squat listed with dumbbells and done
  without is in the log and in History, and no part of what the coach reads.
- **Second look caught:** the first tap on the stepper or a flag made "One dumbbell or
  two?" appear above them, moving them 56dp from under the thumb: the question is below
  them now. A weight picked after "No weight" lost its count. A weighted row saved with no
  weight forgot what the sheet had shown it.

## Saturday 28 November 2026

### Any weight can be typed, and the sheet still names a dumbbell
- **Why:** madCode: "If I use a kettlebell, there's no way to input that weight." And on
  the rules: "I don't like the idea of kettlebell rules being different... let you type the
  weight in but always give you the recommendation in dumbbell weights".
- **Shipped:** "Other weight" under the rack on the Log screen takes a number in pounds, up
  to 150. The coach reads it like any weight and always gives back a dumbbell's: the one at
  or under what was held, then the usual steps. An imported row with a whole-number weight
  off the rack is history now, where it was left out. A dumbbell row usually done with a
  pair takes two that weigh no more than the one kettlebell.
- **Review caught:** the field logged as it was typed, so "12.5" became 125 and
  backspacing over 26 logged 2: it is set with a button now, whole pounds only. Above 50
  every step and conversion fell to 50 (a miss at 150 said 50): steps there are five
  pounds. "As listed" logged the dumbbell named, not the bell held, so the bell had to be
  retyped each class and counted as "heavier than suggested". An imported "dumbbell" at
  100 became history. Weights under the lightest dumbbell had no steps at all: refused.

### A variation word no longer means "go light"
- **Why:** madCode at the studio door: a goblet split squat with a foot on the bench said
  "new: go light" beside a logged split squat with the rear foot on a bosu. On the invented
  history, 74 of the 188 weighted rows without a number were a lift already logged, behind
  a word nobody had written a rule for. The default was "no rule, another lift"; madCode had
  asked for the opposite on the 24th, and I had fixed cases, not the default.
- **Shipped:** a word with no rule takes 0.8 of the nearest logged version, as an estimate.
  Posture and stance words on a lift the legs don't move are the same weight. One leg from
  two is 0.6 whatever else differs, and two from one takes the one-leg weight. One hand and
  two lend each other: the same dumbbell where an arm is the limit, a pair no heavier in
  total where the legs are, half at most where both arms may have held the one. The back
  foot on a bench or a bosu is one thing. A kettlebell is read in pounds. Only a TRX, a band
  alone and bodyweight carry nothing across.
- **Review caught**, by running 1,709 corpus lines against 43 one-session logs: one dumbbell
  held in both hands lent its full weight to one arm; "overhead" took 0.8 on a squat or a
  carry, where the shoulders are the limit; an easier version (a hand on the bench, half
  the range) lent its weight whole; one-leg stances took 0.8, not 0.6, from anything but the
  plain lift; a twinge could be got round through reps that don't convert or a farther
  version; a nearer version that couldn't lend let a heavier, farther one speak; a
  kettlebell row inherited a pair; the result depended on log order. All fixed, each with
  a test.
- **Second look caught:** the older one-leg rule ran first and went round all of the above
  (a one-leg version that twinged still got a number from the two-legged lift); 0.6 was
  taken twice on a lunge; "overhead" blocked the safe way down as well; an easier word took
  0.8 going the wrong way; the ceiling compared dumbbells across different holds. One leg
  now goes through the same rules as every other tweak.
- **Measured:** 228 of 361 weighted rows numbered on the invented history, from 173. Of the
  55 new numbers 42 are lighter than what was then lifted, 9 the same, 4 heavier. Six
  existing estimates changed (four lower, one higher and right, one from 50 to the 15 that
  was lifted), because a nearer version can now lend. Still without a number
  where the lift was logged before: 28, of which 10 are TRX rows, 7 are reps that don't
  convert (a timed set, a single), and the rest ladders and ranges.

### A logged class keeps its sheet
- **Why:** madCode: "Today's sheet disappears almost as soon as I fill it." Once logged and
  50 minutes past its start, the sheet moved on to the next class, and since #312 to History
  when none was booked.
- **Shipped:** the sheet stays until three hours after the class began, logged or not. Each
  row says what was logged for it ("Logged: 2×45 · 7 reps · twinge"). Then it moves on, as
  before, and the class stays in History.

## Friday 27 November 2026

### Rows with no weight can be ticked
- **Why:** madCode: "I would like timed and bodyweight items on the board and tickable.
  Bodyweight items maybe can be treated like weighted items with 0lb? So if I choose to use a
  weight I can log it?" And: "Why not keep "as listed" and "change" as the buttons?"
- **Shipped:** every row Spotter read has "✓ as listed" and "Changed". A push-up ticked is
  done with nothing held (a weight of 0 in the log); "Changed" opens the rack if a weight was
  added. History shows these rows in their class. The sheet never suggests a weight for
  such a row ("Agreed on not suggesting a weight for bodyweight moves"); it says what was
  held last in the row's why. A bodyweight exercise the board missed can be added now.
- **Review caught:** a weighted push-up went into the graded session file as a row with no
  number, a blank the coach was never going to fill: left out now. History reordered a
  class when a row was corrected. "Felt hard" was lost on a range row when another count
  was tapped.
- **Kept, on purpose:** a weight added to a plain crunch counts as a session of "dumbbell
  crunch", its other wording. The review read that as a leak; on the invented history it is
  what gives a "dumbbell double crunch" row its number, the one that was lifted.
- **Also:** the rack is seven keys across at 411dp again (it had slipped to six and an
  orphan), and rows are even on narrower phones.

## Thursday 26 November 2026

### An imported class shows all its rows
- **Why:** madCode: "And the import ignores body weight moves? Is that what we want now that
  we can see past classes?" It was right for the coach, wrong for looking back.
- **Shipped:** a past class from the imported history shows every row the file has, in
  order: bodyweight and timed rows, skipped ones, a weight off the rack. They are of the
  class but of no lift's history, so nothing the coach reads changes.
- **Not done:** a class logged on the phone still shows only its weighted rows; the Log
  screen records nothing for the others.

### A day with no class opens on History
- **Why:** madCode: "If there are no classes booked today or tomorrow, shouldn't it open to
  the history tab?" Today had one sentence to say.
- **Shipped:** with no class today or tomorrow, nothing left to log and no build waiting,
  the app opens on History. A tab chosen by hand stands. A class without a board yet is
  not a day off: that stays on Today.
- **Review caught:** a class already logged still counted as one to log, so the rule waited
  for the third day off; a build found a moment later, a rotation, or yesterday's reading
  on coming back could move the screen. The tab is now decided once per opening, from a
  fresh reading.

### A dark theme
- **Why:** the last piece of the design pass: the app was light only.
- **Shipped:** the app follows the phone's light or dark setting. Colours live in one palette
  (`Theme.kt`); the window is the page's colour before the first frame; the system bars'
  icons follow.
- **Tested:** every tab and the Log screen drawn in dark, with hardly any near-white allowed.

### The Log screen is tidier
- **Why:** the third piece of the design pass: three button styles, a rack three rows tall,
  and Clear as loud as the choices.
- **Shipped:** the rack is narrow keys in two rows, still one tap a weight. "Felt easy" and
  the rest are the same pill as the choices, tinted with a tick when on. Clear and Remove
  are plain words.
- **Review caught:** seven keys across were 41dp wide on a 360dp phone, where a thumb on 40
  could log 35. The rack now takes as many across as stay 48dp wide, and a test measures
  every key on a narrow phone.

### Past classes can be looked back at
- **Why:** madCode: "I'm noticing I can't review my old class history". The second piece of
  the design pass.
- **Shipped:** under History, the classes with a logged weight, newest first, the phone's log
  and the imported history together. A class opens its rows; a row opens that lift over
  time. An opened sheet row has "Past sessions", so a number can be checked against what it
  was worked from. Read only.
- **Review caught:** a sheet row whose number came from another wording had no way to its
  sessions; a lift whose history was removed left the tab empty; "Past sessions" landed
  inside a class left open earlier; the list lost its place on every tab switch; a lift was
  headed by its newest wording, not the one opened.
- **Not done:** correcting a past row; reaching a lift from the Progress card. With the
  calendar refused nothing is loaded, so History is empty then too.

### Three tabs, and a sheet that leads with the number
- **Why:** a design pass, at madCode's ask. Everything sat on one scrolling screen; on the
  sheet the number was the size of the exercise's name, with the reader's filing key under it.
- **Shipped:** tabs along the bottom: Today (the sheet and the log), History (the Progress
  card; past classes come next) and Settings (words to sort, the imported history, the backup
  folder, the version). On the sheet the number leads each row, large, with a few words under
  it on where it comes from; a row says its own warning; the plain name is in the row's
  "why"; "Log this class" is under the rows. The app's name no longer heads the screen.
- **The review caught:** the log opened as far down as the button had been; TalkBack heard
  the number apart from its exercise; an offer under the number pushed the exercises out of
  line and, at large text on a narrow phone, squeezed them to a few letters; after a night in
  recents the app could open on Settings; a "not sure" row no longer said where to fix it.
  Its second look: the return to Today only worked when Android rebuilt the screen, not on
  an ordinary return to the app; an offer was heard twice; a "no number" row repeated itself.

## Wednesday 25 November 2026

### The counts file comes off the phone
- **Why:** madCode's per-lift answers became the app's own defaults, so "Add your dumbbell
  counts" asked for a file that would only repeat them. madCode: remove it.
- **Shipped:** the button, its storage and its messages are gone from the phone. The replay
  tool still takes the file (`-Pcounts`), for grading in private. A ruling the defaults can't
  express goes into the movement list for everyone, as the sumo squat did.

### A word Spotter doesn't know is sorted by tapping it
- **Why:** the card listed unknown words but could do nothing with them; each one costs a row
  its number. madCode tried a mock-up and said the flow was right.
- **Shipped:** tap a word, then "Ignore this word" or "It's another name for…" with a search
  over the exercise list. The card says what the answer will do before the yes, and lists the
  answers with an Undo each. An answer is laid over the lists, so every board, and an
  imported history, is read again by it.
- **The review caught:** an answer for "press", "rotation" or "reach" was read before the
  neighbours that settle those words, so ignoring "press" turned "squat to press" into a
  plain squat on every board; such words, and counts, now take no answer. The say-back gave
  the wrong reason, and offered a yes, when an answer would change nothing. Two quick answers
  could be saved out of order, and a rotation before a save landed lost the newer one.
- **Due by hand:** DEVICE.md, "Sorting a word".
### The usual counts are seeded from madCode's answers, and the Log screen starts from them
- **Why:** madCode: the boards are the same for everyone, so one member's experience of a
  lift is a fair default for all, to be overridden while logging.
- **Shipped:** madCode's own answers, lift by lift, are the list's usual numbers (their call
  to publish them: counts only). New: chest press, bicep curl and skier swing two; pullover
  one; a sumo squat one, while a plain squat still goes either way. On the Log screen a row
  whose count nobody has said starts at the usual number, and "One dumbbell or two?" stays
  on show so it changes in one tap.

## Tuesday 24 November 2026

### Walking, curtsy and cross-back lunges join the linked lunges
- **Why:** madCode: yes, link them.
- **Shipped:** a walking lunge takes a straight lunge's weight; a curtsy or cross-back lunge
  (one move, two names) starts at 0.8 of it, like the lateral lunge. A lateral lunge and a
  crossed one say nothing of each other.

### A lift nobody counted takes its usual number
- **Why:** someone importing a history with no counts file of their own had every unsaid
  count left unknown, which blocks the one-arm and alternating links. madCode: the app
  should start from a guess.
- **Shipped:** ten movements carry the number they are usually done with (two for a deadlift,
  Romanian deadlift, chest fly, lateral raise, upright row, high row, tricep kickback; one
  for a tricep extension, good morning, halo). It is the last word, after the line, the row
  and the owner's counts file, and the home screen says how many rows rest on it.
- **The review caught:** the guess was applied to every wording of the lift, so a sumo
  deadlift read as two dumbbells and doubled its goblet version. Now only the plain lift, and
  never where the owner's file has a rule for it.
### Three moves named from coaches' videos
- **Why:** "TRX bridge row" and "side plank pendulum with kickstand" read as "not sure".
  madCode: look them up as Orangetheory coaches show them.
- **Shipped:** "TRX bridge row" (a row on the straps with the hips held up: one move; a bare "bridge row" stays unread) and "side
  plank pendulum" (a side plank with the top leg swinging; "with kickstand" is the easier
  support). Both are done with nothing held, so the sheet says "no weight".
- **Also:** "cross carry to halo" reads as the coaches' "cross catch halo" (one weight brought
  up with one hand, caught at the chest with the other, circled round the head). No coach
  source uses the board's name; madCode recognised the move from its description. It is its
  own exercise and borrows nothing from a plain halo.
### A step earned long ago is held once first
- **Why:** two clean sessions at a weight, then months without the lift, and the sheet still
  said to go up. madCode: hold.
- **Shipped:** when the lift was last done more than eight weeks before the class, a step up
  isn't taken or offered as a test; the sheet holds the weight last done and says how long
  it has been. A typed-in row and the replay follow the same rule.
- **The review caught:** the gap was measured from the session the number rests on, so
  someone doing the lift weekly at other reps was held; the reason promised "then up" where
  a twinge, a big jump or other reps decide otherwise; a typed-in row didn't get the date.

### Lifts filed under different names lend each other a first number
- **Why:** a reverse lunge after months of forward lunges said "new: go light". madCode had
  agreed the set: forward and reverse the same, lateral at 0.8, a split squat at 0.6.
- **Shipped:** an estimate across those movements, by the same rules as a tweak's: what was
  held, never a step up, nothing from a twinge, and the lift's own other wording first.
- **On the yardstick:** 170 of 361 rows with a number (167 before).

### The dumbbell counts file is picked on the phone
- **Why:** the import read the counts file only in the replay tool; the phone's history still
  had rows with no count, which blocks the one-arm, alternating and goblet links.
- **Shipped:** "Add your dumbbell counts" on the home screen, beside the history. The file is
  kept with the history, the history is read with it, and the card says how many lifts it
  rules on and how many rows took their count from it.
- **Due by hand:** DEVICE.md, importing a history, step 8.
### Board lines the reader couldn't name

A row whose line reads as "not sure" never reaches the coach, on the sheet or from an imported
history. A batch of such lines from the boards now reads:

- "step-down squat" and "step-down reverse lunge" are movements of their own (a step off the
  bench into the squat or lunge), not two movements side by side.
- "low bench high plank" and "bench high plank" are positions, not a bench and a plank in
  conflict. "plank up-down" ("up and down", "up & down") and "frogger" are listed.
- "dumbbell goblet …" is a goblet hold: goblet says how the dumbbell is held.
- "clean to press" is the clean and press. "rear foot on bosu" is a stability.
- A small count right after "to" in a combo ("to 2 x calf raise") is passed over: it says how
  often, not what. Anywhere else a count still leaves the line unread.
- **Still a gap:** "dumbbell sumo squat to frogger" reads but gets no number from the squat,
  because the combo's dumbbell is put on the frogger too. Taking it off changed the key of
  combos already logged on the phone, so that needs its own change.
- **The review caught:** the first version dropped any count in the words, so "3 x 8 x squat"
  read as three reps and got a heavier number, and "squat and 8 x deadlift" read as one combo.
  Its second look caught the frogger fix orphaning logged combos, which was taken back out.

Left unread, because the boards don't make them plain: "cross carry", "pendulum with
kickstand", "TRX bridge row". On the whole corpus 46 strings that were "not sure" now read and
no reading that existed changed.

### A band doesn't decide whether a row takes a weight
- **Why:** "mid band upright row" showed "no weight", read as a band with nothing held. madCode
  sent a picture of a banded row: the band is round the wrists, pulled apart, across the lift.
- **Shipped:** a banded row takes a weight exactly when the same row without the band would,
  and the two lend each other their number as an estimate. A lateral walk in a band stays
  weightless (madCode doesn't recall holding anything for one).
- **On the yardstick:** 165 of 361 rows with a number (158 before).

### The owner's dumbbell counts file
- **Why:** the private grading found the rows still blank or low mostly carried "(count?)": the
  history says how many dumbbells only for some movements, and "alternating", one arm and the
  goblet link all need it. madCode ruled on their own lifts with the gym-coach session, in a
  private file beside the history.
- **Shipped:** the import and the replay tool read that file (`-Pcounts=…`), filling a count
  only where neither the line nor the row says one. Tested on invented values; the format is
  in COUNTS-FORMAT.md.
- **Next:** picking the file on the phone, beside the history.

### The Progress card names exercises in words
- **Why:** madCode's phone showed "chest fly [position=floor]" and "lateral shift
  [implement=one dumbbell, both hands]": the key an exercise is filed under, not its name.
- **Shipped:** "floor chest fly", "goblet lateral shift", "single arm split stance high row".
  The reasons under "Why this number" use the same names.
- **The review printed the name of every exercise in the corpus** and found the first try
  wanting: "hold squat", "stick bicep curl", "high plank plank", and a combo saying "single
  arm" before each of its parts. Rewritten in the order a person says it.

### Harder tweaks start lighter, and one dumbbell against two
- **Why:** madCode approved the rest of the tweaks after a research round on which of them
  "the same weight" would be clearly wrong for.
- **Shipped:** a first go on a bosu, with a slow lower, a pause or a pulse, or in a staggered
  stance starts at 0.8 to 0.9 of the plain lift, rounded down. A grip, a decline, kneeling or
  a kettlebell start at the same weight. One dumbbell in both hands starts at 1.5 of one of
  the pair on a squat, lunge or tricep extension, and at 2 on a deadlift.
- **On the yardstick:** 158 of 361 rows now have a number (140 before).
- **The review ran every corpus pair again** and found twice-the-pair applied to every hinge
  (a good morning, a swing), a goblet version in the log blocking a nearer plain one, a y-bell's
  26 lb landing on a dumbbell row, a hammer curl's weight on the plain curl, and kneeling
  carried onto a push press. All fixed; kettlebells and y-bells take no estimate for now.
- **Research:** TRAINING.md, 11 and 12. About half the factors have a study behind them; the
  rest are reasoned, and lean light.
- **Not built:** "reverse grip" on these boards means palms up, the ordinary curl, so the
  factor found for a palms-down curl has nothing to apply to.

### A tweaked lift takes an estimate
- **Why:** madCode, going through the blank rows one question at a time: "I'm very rarely going
  to want to say 'new: go light' if it's literally the same exercise with minor tweaks."
- **Shipped:** a lift never logged in these words takes the weight its nearest logged version
  last held, shown as "est.": one arm, "explosive", a band, sumo, incline. One leg's 0.6 shows
  "est." too. "Overhead tricep extension" shares a history with the bare one outright.
- **On the yardstick:** 140 of 361 rows now have a number (128 before).
- **The review ran every corpus pair through it** and found a weight held in both hands could
  land in one arm, one arm's weight doubled onto a lunge, the later of two near versions winning
  over the lighter, and a conversion lending more than was ever lifted. All fixed, at the cost
  of six rows.
- **Research:** sumo against a regular stance is in TRAINING.md, 10: the same weight, and no
  reason to try heavier.

## Monday 23 November 2026

### A heavier weight vouches for a lighter one for eight weeks
- **Why:** after 30 clean, a clean 25 went straight back to 30 however long ago the 30 was.
  madCode: add a limit, six to eight weeks.
- **Shipped:** eight weeks. After that the 25 goes up on two clean sessions of its own.
- **What the research says** (TRAINING.md, 9, new): strength holds three to four weeks with no
  training at all and then falls; nothing measures a lift left out while training goes on, so
  eight weeks is cautious. It counts in weeks, never sessions, so the limit is in weeks.

### A step earned at other reps is offered as a try
- **Why:** madCode: this is the point of the app over a notebook. Two clean sessions at 8 reps
  earn a step up, but a board asking 6 or 12 next got only the converted weight, and the step
  was dropped.
- **Shipped:** the sheet keeps the converted number and adds "try 30 if set 1 felt easy", the
  dumbbell above it. Not after a twinge, and not when no step was earned.

### Wordings that leave the weight alone share a history
- **Why:** madCode asked whether Spotter's silence could have been found here. It could: an
  invented lifter working through the public board corpus, same weight every time, got a
  number on 110 of 361 weighted rows. Most blanks were a movement lifted before in other words.
- **Shipped:** "alternating", "dumbbell", "floor" or "bench" on a lying lift, and "seated" or
  "standing" on an upper-body lift no longer make a new exercise for the coach: such wordings
  share the number, the two clean sessions and a twinge. It is on in the app.
- **The review ran every corpus line through it** and found grip words don't belong: boards
  set "close grip chest press" beside "chest press", and the lighter one would have pulled the
  other's number down. They are left out, for madCode to rule on again. It also found a
  triceps extension on a bench merged with the overhead one, a combo's "no number" bypassed
  through its other wording, and the Progress card listing one step twice. All fixed.
- **On the yardstick:** 128 of 361 now. What is left blank is mostly words that do change the
  weight (one arm, a tempo, one leg, sumo, a band): each needs a factor from madCode.
- **Replaces** the per-movement switch and its one link, which the grading on real history
  showed never fired. The replay tool's flag is now `-PnoShared`, to compare both ways.

### A range asks which count was done
- **Why:** "✓ as listed" on "8 - 10 x" saved 8 reps without saying so, and the coach only goes
  up from the top of a range.
- **Shipped:** a line with a range has no tick. It shows a button for each count (8, 9, 10),
  in the board's own numbers, and the one tapped is saved at the sheet's weight. A line with one
  count keeps its tick. madCode chose this from four mocked options.
- **Also:** madCode's answers to nine of the ten open questions are in BACKLOG.

### The run closes
- **Why:** you said to end cycles when they ran out of things to do. After cycle 32 every item
  left needs one of your answers, and a cycle doesn't guess one.
- **Done:** the 4-hourly task is switched off, not deleted, so it can be turned back on.
- **To start again:** answer on the morning page or in BACKLOG, then ask for cycles.

## Sunday 22 November 2026

### Cycle 32: tread and rower instructions aren't rows
- **Why:** the review list showed it on a real week of boards: "Clear screen", "Set monitor to
  14 minute count down", "30 sec recovery row" and the like sat on the sheet as "not sure"
  rows.
- **Shipped:** the reader takes them for what they are, instructions, so they are no longer
  rows. On the board corpus and the last four days of the feed (12,180 lines), 544 lines went
  from "not sure" to instruction, and 9 two-station block titles are read as headings.
- **Five wrong reads fixed:** "1 min row" and "row until time is called" are the rower; they
  were being read as the dumbbell row, which could have borrowed its number.
- **Nothing else changed its reading**, checked line by line before and after.
- **The review tried 145 made-up lines** and found the first rules too greedy: "30 sec row
  (single arm)" would have vanished from the sheet. Now only the rower's own notes (a tempo, a
  stroke rate) keep such a line an instruction, and a line that names an exercise after
  "When done" is still a row. The second look found a dumbbell note that mentions a tempo
  ("30 sec row (single arm, slow tempo)") still hidden: a note that names an arm, a dumbbell
  or a weight now keeps the row.
- **Also:** a row shows "&" where the feed wrote "&amp;".

### Cycle 31: the words Spotter doesn't know yet
- **Why:** the part of step 6's review screen that needs no ruling from you.
- **Shipped:** a card under Progress, "Words Spotter doesn't know yet". It reads the boards kept
  on the phone and lists the unknown words of each "not sure" line, the ones seen on the most
  days first, with a line they were on. Read only: nothing can be sorted yet.
- **On a real week of boards it found** mostly tread and rower instructions that the reader
  takes for exercises, and three real gaps in the lists. Both are in BACKLOG.
- **For you:** how sorting a word should work, and what sharing a board should send, are in
  BACKLOG, "Your call". Those two are what is left of step 6.

### Cycle 30: is the advice working
- **Why:** the handoff's "know whether the advice is working: are the suggested weights
  completed?", and it needs no ruling from you.
- **Shipped:** two lines at the foot of the Progress card, for the last four weeks: how many
  of the sheet's numbers you did as suggested, and how many you lifted heavier, or lighter or
  came up short on.
- **Counts, not a grade.** The scorecard still does the grading, on the export. Rows that
  can't fairly be compared (one you added, an easier version, a ladder logged by its heaviest
  round) are left out.
- **Dropped after review:** a "rows had no number" line. The classes you logged on 22 Nov,
  before the log kept the sheet's number, would have been counted there untruly.

### Cycle 29: progress, what went up and what is next
- **Why:** step 6's first slice, and the one that needs no ruling from you.
- **Shipped:** a "Progress" card under the sheet. "Went up in the last 4 weeks" lists what
  you lifted heavier than the clean time before, at the same reps. "Next" lists what goes up
  a dumbbell next time, and what is one clean session away. It appears once there is
  something to say.
- **It reads your log and the imported history by the sheet's own rules**, so it never
  promises what the next sheet won't show.
- **Found on the invented history before review:** "Next" had no time limit and filled with
  exercises last done months ago; it now keeps to the last four weeks.

### Cycle 28: the skills and instructions, checked against what cycles did
- **Why:** the review was overdue (due around cycle 12).
- **Done:** a reader with no stake compared the skills, the CLAUDE.md files and the practices
  with 27 cycles of notes. Rules that cycles had relearned were moved up or reworded so they
  cover the case (run a new command for real; a due review is the audit; falsify in a
  worktree). Six lessons that kept coming back are now in `spotter/CLAUDE.md`, and the cycle
  log is back to its last ten entries. Nothing about the app changed.
- **For you:** four places where two instructions disagree are in BACKLOG, "Your call".
- **Not built:** your own measured ratio in place of the 0.6 one-leg factor; BACKLOG says why.

### Cycle 27: strength per movement, the switch and its first link
- **Why:** step 5. The Log screen's list is done but for your calls.
- **Shipped, switched off:** a rule set the app doesn't use (`Rules`), and the replay tool's
  `-PperMovement` to grade it. Its first link: an exercise done one side at a time
  ("alternating bicep curl") starts from the dumbbells of the plain one, and the other way
  round, where the plain rules say "new: go light".
- **Nothing changes on your phone.** On the invented history, the switch numbers 431 of 880
  lifted rows where the plain rules number 420; whether those numbers are good is for the
  scorecard on your real history to say (REPLAY.md).
- **The review found two ways the link could say too much**, both fixed: a single dumbbell
  held in both hands was lent to each arm (double the load), and the "never a step up" cap
  compared against the last session at any reps. It now lends only between two-dumbbell
  versions, and at most what was held the last time these reps were asked.
- **Waiting on you for more links:** which variations share a weight (BACKLOG, Your call).

### Cycle 26: two classes in a day, and two Log-screen leftovers
- **Why:** from earlier reviews; small, and the first could put a wrong number on a sheet.
- **Fixed:** with a morning and an evening class of different formats, the morning's sheet read
  the evening's log as its history. Now a class reads a row of another class the same day only when
  that row was first logged before it started.
- **Also:** an added row not yet saved has "Remove". A logged row whose line Spotter can no
  longer read still shows what is logged, and can be cleared.
- **Left:** two classes of the *same* format in one day still share a log (BACKLOG).

### Cycle 25: add an exercise the board missed
- **Why:** next on the Log screen: the coach swaps one in, or the board leaves one out.
- **Shipped:** under the rows, "Did one the board missed?": type it as the board would say it
  ("8 x chest press"), tap "Add an exercise", and it is a row under "Added by you" with the
  same rack, reps and chips as the rest. It feeds the next sheet like any logged row.
- **A gap beats a guess here too:** a line Spotter can't name in full isn't added, and the
  screen says which words it didn't know. Nor is one with no weight, or with no reps or time.

### Cycle 24: a weight for each round of a ladder
- **Why:** next on the Log screen, and you asked what would make a ladder's number better.
- **Shipped:** on a ladder row, pick a weight under "Changed", then "+ Each round": each
  round gets its own weight on a − / + stepper. Every round starts as a copy of the one
  before, so "20 / 25 / 30" is two taps. "One weight" goes back.
- **What it changes on the sheet:** a ladder logged this way counts at round one's weight, so
  it can go up like any other row. A ladder logged with one weight still only holds.
- **The review ran real sequences and found the first version could make a number worse:**
  "20 / 25 / 30" dropped the sheet to 20 where "30, the heaviest" held 25, and "30 / 25 / 20"
  twice went up to 35. Now a ladder that started light is read by its heaviest round, as
  before; one that went lighter as it went on holds; a stop or a twinge is put on the heaviest
  round. Also fixed: rounds said on a log carried over from another board were dropped.
- **Not yet:** a later round's weight says nothing to a straight row of those reps (BACKLOG).
- **The log's table gained a column** (version 3); a log from the build on your phone is kept,
  and a test opens one to prove it.

### Cycle 23: a documentation pass
- **Why:** due, after eleven PRs in a day.
- **Done:** the docs checked against the code by a reader with no stake in them. DESIGN said
  nothing was logged yet, had two Screens sections, and described four things as working that
  aren't built (the review list, a second borrowing factor, the corpus grade, a miss warning);
  BACKLOG still listed two done items as open and step 3 as unticked. All corrected; "Your
  call" now holds the four questions that are open and what was settled.
- **One line on screen changed:** the calendar note said Spotter reads today's and tomorrow's
  entries; it also reads the two days before, for a class not yet logged, and now says so.

### Cycle 22: two clean sessions to go up
- **Why:** your answer on the morning page and in chat: up after two ticks, or one that felt
  easy, and any settled weight needs two ticks before the next step.
- **Shipped:** one clean session now holds the weight ("up after one more clean session, or
  one that felt easy"). Two clean sessions in a row at the same reps and weight go up a
  dumbbell; one that felt easy goes up at once. If you lift above the sheet's number and it
  is clean, that becomes the number and waits its own two. "Felt easy" in an imported
  history counts too.
- **This slows every number down**, by design. Grades from the replay tool before and after
  this change aren't comparable.

### Cycle 21: your history on the phone
- **Why:** step 4's last part: the sheet says "new: go light" on every row until it has
  history.
- **Shipped:** "Import a history file" at the bottom of the home screen. Pick your
  `history.jsonl` once and the sheet's numbers come from it and from what you log. The screen
  says how many rows were read and how many were left out, by reason. You can replace or
  remove it; your own log is never touched. A day that is in both your log and the file
  counts once, as you logged it here.
- **To check on the phone:** DEVICE.md, "History import".

### Cycle 20: the replay tool
- **Why:** the gym-coach session asked for a way to grade Spotter's coach on your real history
  without a phone, in private.
- **Shipped:** one command replays a history file: for each class, the sheet the coach would
  have made from the days before it, beside what you lifted, as a file the scorecard grades.
  It prints counts only and refuses to write inside a git checkout. `docs/REPLAY.md` has the
  command. No switch for strength per movement yet: that is step 5.
- Tested on invented histories only, including Carry's invented lifter (163 classes).

### Cycle 19: reading your history file
- **Why:** step 4. The sheet says "new: go light" on every row until it has history, and yours
  is in gym-coach's file.
- **Shipped:** the coach can read that file's format. Nothing on the phone yet: picking the
  file is next, then the replay tool. A row is taken only when its exercise, weight and reps
  can all be read; the rest are counted by reason (skipped, no weight, form broke down, not
  named, reps unclear). Tested on invented rows only, including the 1,326-row invented
  history in Carry's fixtures.
- **Order changed:** this went ahead of the rest of the Log screen (two classes a day, add an
  exercise, each round), which stay in Next.

### Cycle 18: a log follows the exercise when the board changes
- **Why:** your answer ("1 yes"): rows logged from a borrowed board should carry over to your
  own board's rows with the same exercise.
- **Shipped:** log from the other format's board, and when your class's own board is posted the
  log moves to the matching rows, with the weight and reps you logged. Anything with no
  matching row is listed at the bottom of the Log screen under "Logged, but not on this
  board", with a Clear button; it still counts until you clear it. The same happens when a
  board's poster revises a line after you've logged it.

### Cycle 17: the log goes to a folder you pick
- **Why:** step 3's backup: the log shouldn't live on one phone only.
- **Shipped:** the bottom of the home screen says where your log is. Choose a backup folder
  once, and Spotter copies the log there after each save and once a day: a file per class in
  the scorecard's shape, and one file with everything. If the copy fails, it says so and asks
  you to choose the folder again. Android's own backup now keeps the log too.
- **To check on the phone:** DEVICE.md, "Backup folder".

### Cycle 16: the export, from the log
- **Why:** step 3's export: the file the scorecard grades, and a copy of everything you log.
- **Shipped:** the coach can turn the log into files: one scorecard session per class you've
  logged, with the number the sheet showed you beside what you lifted, and one file holding
  every event. Nothing writes them to a folder yet; that, the schedule and Android backup are
  next.
- **Review caught:** two classes on a day whose names cut down alike would have overwritten
  each other's file; correcting a row replaced the number the sheet had shown with a later one;
  a ladder counted in totals went out with halved rounds; a damaged row could be graded.
  All fixed and tested, and the tests now check the cases the first ones let through.

### Cycle 15: which class, once you've logged
- **Why:** your answer ("tomorrow's sheet as soon as today's is logged"), and the review's
  finding that a class not logged within three hours could never be logged.
- **Shipped:** once today's class is logged, the sheet shows your next one, so the evening
  before a morning class you see that class. And a class you haven't logged stays at the top
  of the screen for two days ("… isn't logged yet · Log it"), whatever the sheet below shows;
  once logged it becomes a quiet "Change the log for …".
- **Review caught:** saving one row mid-class would have swapped the sheet for tomorrow's (now
  only once the class is over); after a save the old sheet could sit there without its log
  while the next board was fetched, as if the save were lost; a class in the calendar under two
  titles was offered beside itself; a theme entry could reopen a logged day after three hours;
  the banner nagged about a class with nothing to log. All fixed and tested.
- **Left, in BACKLOG:** a class logged from a board that has since changed reads as "isn't
  logged yet"; two classes in one day share or cross logs; the banner can't be dismissed for a
  class you chose not to log (it goes after two days).

### Cycle 14: pick the weight from the rack
- **Why:** the logging review found "changed" on a new row saved a made-up 2×10 before you'd
  picked anything, assumed two dumbbells, and took eight taps to reach 40.
- **Shipped:** "changed" opens the whole rack, thirteen weights, one tap each, with last time's
  weight shown above it. Nothing is logged until you pick. "One dumbbell / Two" starts from what
  is known (the board's words, the sheet's number, your last log) and otherwise from neither,
  with "One dumbbell or two?" asked on the row.
- **Review caught:** a mis-tapped "changed" couldn't be closed; "as listed" and "changed" could
  both look selected; nothing asked for a count that wasn't known; saying how many dumbbells
  on a listed ladder made it count as a changed one; the rack jumped down a line after the
  first pick; "last time" could show the earlier of two logs from one day. All fixed.

### Cycle 13: the logging rules, after their review
- **Why:** the review of the day's logging decisions found numbers going wrong; these are the
  ones in the coach that needed no answer from you.
- **Shipped:** a ladder logged with one weight holds instead of raising round one. A twinge
  holds the weight and always says so on the row, even as your first log of an exercise; the
  latest twinge counts, not the lowest. "Felt hard" waits a class before going up. Each rep
  count keeps its own history, so a board that swaps 8s and 10s moves each up by itself. Each
  logged row keeps the number the sheet showed, for the scorecard. Your phone's log is carried
  over to the new format.
- **Review caught:** my first version walked the number down on alternating rep counts and
  never back up; raised a ladder's weight when converting to other reps; lent a twinged lift's
  weight to its one-leg version; and left ladders already on the phone able to step up. A
  second look at the fix caught more: a session from long ago could bring back a much heavier
  number; a twinge at 8 reps allowed the same weight for 12; an old twinge capped for ever; and
  the arrow could disagree with its reason. All fixed and tested.
- **Left:** a class logged before this update and reopened after it won't show its rows as
  logged (their ids changed format). Nothing is logged on your phone yet, so it wasn't bridged.

### Research: what the rules rest on
- **Asked:** "shouldn't the science have an opinion?" on when a tick raises the number, and to
  check gym-coach's research list rather than trust it.
- **Shipped:** `docs/TRAINING.md`: eight topics, each with how sure it is, what it means for
  Spotter, and sources checked against the papers. gym-coach's 16 sources are all real; five
  citations were corrected and one dropped.
- **What it says, in short:** no trial settles when to go up; the consensus is two good
  sessions in a row, and reaching the top of a range first. "Felt easy" is trustworthy,
  "felt hard" weakly so. Converting between rep counts is a rough guess. The pain rules and the
  0.6 one-leg factor are choices, not findings.

### Your answers: the last board words
- **Asked:** ten words the boards use that Spotter couldn't read. You answered all ten.
- **Shipped:** "hand on bench", "foot on bench" and "feet in straps" are setups, kept apart from
  the same move without them. Tap squat jump, single leg hop, split squat hop (same lead leg),
  bent arm lateral raise, straight arm sit-up (arms straight overhead, as in your video), overhead
  reach (one arm or both, so neither is recorded) and the reach after a chest press are moves of
  their own. Rows named in full: 1,379 to 1,404 of 1,546 (91%). A "reach" anywhere but after a
  chest press stays "not sure": the review caught "high plank alt lateral reach" being read as
  the press's reach.
- **Also:** a row logged from a borrowed board carries over to your own board's row with the
  same exercise, your call; it's built with the Log screen's second half.

### Your answer: one set short
- **Asked:** with one set logged, should one rep short drop the next number? You chose "hold
  unless three or more short".
- **Shipped:** a single logged set has no first set to miss. One or two short holds the
  weight, three or more drops a step. With a twinge as well, the weight is capped at what you
  held, not a step under it. Several sets logged are judged as before.
- **Also:** `scorecard.py` grades Spotter's example export (exit 0, numbered and close 67%, as
  expected), so the export's shape is settled.

### Cycle 12: the Log screen
- **Why:** step 3's centre: what was done, logged in the car in under a minute.
- **Shipped:** "Log this class" under the sheet. Each row is "✓ as listed" or "changed": the
  heaviest dumbbell, one or two, and the reps, with felt easy or hard, twinge, had to stop and
  easier version one tap away. Save keeps it in the log, and the next class's numbers come from
  it. Reopened, the screen shows what you logged, and saving again only writes what changed.
  "+ Each round" and "Add an exercise" are next.
- **Review caught:** the class moved on to tomorrow's an hour after it started, so it could
  never be logged in the car (now three hours); a screen opened on an out-of-date log could have
  removed rows saved since; a save could be seen half-written; a number with no count couldn't
  be given one; the steppers' + went off screen at large text; TalkBack didn't say which row a
  "twinge" was for; and the next class replacing this one mid-log would have saved the rows
  under its date. All fixed and tested. Rows logged on a board since replaced can't be cleared
  yet: in BACKLOG.md.
- **For you:** one question in BACKLOG.md's "Your call": one rep short on the one set logged
  drops the next number a step.

### Cycle 11: ready for the Log screen
- **Why:** the three things cycle 10's review said the Log screen needs first.
- **Shipped:** each row on the sheet has an id that stays put when the kept board is swapped for
  the fetched one, or the board is tidied after posting, so a set you log lands on the row you
  did. "New: go light" is now a fact the app knows, not words it matches. What Spotter read and
  why the number, the two lines logging shows back, now have their own tests. Nothing on
  screen changes.
- **Review caught:** the first id took the line's raw text and the block's full heading, so a
  fixed capital or a changed "12.5 minutes" would have orphaned logged sets. Fixed and tested.
  Two smaller cases are left for the Log screen (BACKLOG.md).

### Cycle 10: the log, and a review of the whole
- **Why:** step 3 starts: classes have to be kept before they can be logged on screen.
- **Shipped:** the event log on the phone. It only ever grows: a correction or a removal is a new
  entry beside what it changes, and each logged row keeps the exercise it was read as, so a
  later change to the word lists never relabels your history.
- **Review caught:** one damaged stored row would have stopped the whole log from reading, and
  a weight no dumbbell has stopped the coach; a ladder had no stated unit, so a total stored
  where reps a side were meant would have counted every set as a miss; unwritten entries could
  collapse into one; and a change to the key's format would have made all history vanish. All
  fixed and tested.
- **The architecture and test review** (due around now) found a real bug, fixed here: a ladder
  written in totals ("6 / 8 / 10 total") was read as 6 a side, not 3. Its other findings are in
  BACKLOG.md: three to do before the Log screen, the rest for a tidy-up.

### Cycle 9: the sheet on the phone
- **Why:** the end of step 2: the glance before class.
- **Shipped:** the home screen now shows the next class's sheet: its date and start, notes when
  the board is borrowed or from an earlier day, warnings first, then each row with the board's
  words, what Spotter read, and the number. A tap on a row says why. Spotter asks for the
  calendar once, on first open. **Step 2 is done.**
- **Review caught:** a rotation or a cold start blanked the sheet until the fetch finished, up
  to about 45 seconds on weak gym signal; the board kept on the phone now shows at once and the
  fetch refreshes it. Also: "Allow the calendar" lingered after it was allowed; dismissing the
  dialog once sent the next tap to settings; two loads could write one file; a long reason
  squeezed the board's words to a sliver at large text; the outage note said "today's" for
  tomorrow's class; "why" on a new row said nothing; and TalkBack read "▲" as a triangle. All
  fixed and tested.
- **For you:** after this update, open Spotter and allow the calendar; DEVICE.md says what to
  check. Until logging (step 3), weighted rows say "new: go light".

### Cycle 8: today's board on the phone
- **Why:** step 2 starts: the phone has to know which class is next and have its board.
- **Shipped:** the phone fetches the day's board from the public feed and keeps a week of them;
  when the day's can't be fetched it falls back to the last one kept, marked with its date. The
  class comes from the calendar's next booking, and a class with no board borrows the other
  format's, labelled. Checked against the real feed: yesterday's file reads, today's isn't
  posted yet.
- **Review caught:** every evening, tomorrow's board isn't posted yet, and today's would have
  shown as tomorrow's, marked as an old board; a "not posted yet" is now told apart from an
  outage. Also: a class with no format ("Tread 50") let tomorrow's class show in its place; an
  empty feed file hid the last good board; cancelled and declined bookings counted; and the
  all-day and timed calendar entries had no test. All fixed and tested.
- **For the next cycle:** the screen, and the one-time calendar permission prompt. Until then,
  nothing on the phone changes.

### Cycle 7: the scorecard export
- **Why:** the switch from Carry is decided on the scorecard, so Spotter has to write what it
  grades. The last item of step 1.
- **Shipped:** a session file per class: each row's suggested and lifted weight per dumbbell,
  the count apart, null where the sheet had no number, and blank rows not counted as skipped.
- **Review caught:** the first version only borrowed some of Carry's field names, with its own
  schema, `reps` as a list and no `sheet_id`, so a grader written for Carry's files could skip
  or crash on it. It is now Carry's format field for field. Also: a set could be logged
  against another row, and the example file could drift from the code. Both fixed and tested.
- **Step 1, the coach core, is done.** Next: the phone shows today's sheet (step 2).
- **For you:** one check only you can do. Run `scorecard.py` on `docs/scorecard-example.json`, an
  invented class, and say whether it grades.

### Cycle 6: the sheet
- **Why:** the last piece of the coach before the phone can show today's numbers.
- **Shipped:** `Sheet`, from a class's board lines and the log to the rows the glance shows: the
  board's words, then the number with ▲ ▼ =, a test weight on a big jump, or "no weight", "new:
  go light", or "?" with the reason on top. Combos take the lightest of their parts done the
  same way; push-ups, planks and bodyweight lines want no weight.
- **Review caught**, on the corpus and the feed: a combo took its heavier part's number when
  the lighter part had none, or hurt, or was held differently ("deadlift to high pull" at the
  deadlift's weight); TRX, holds, pulses and unflagged bodyweight moves (pull-up, v-up) wanted a
  weight, while a single-arm press with a mini band didn't; a nested "Back-to-back complex:"
  heading lost its block; "45 sec base", "30 sec rest", stroke-rate and "member choice" lines
  showed as rows; a change of reps showed ▼; and a curl on one leg borrowed 0.6 of a curl. All
  fixed and tested. The first recovery rule also hid "30 sec of active recovery: bird dog"; it
  now takes only a whole line of recovery.
- **Found on a real board:** the post's title, "90 sec recovery", "1 min to transition to the
  rower" and lone backslashes were rows. Now they're not, and Carry's 1,546 exercise rows are
  unchanged.

### Cycle 5: the suggested weight
- **Why:** the first piece that puts a number on a row; madCode asked for faster progress on
  step 1, so progression came before the corpus grade.
- **Shipped:** `Progression`, from a log of sets to a weight with its reasons and ▲ ▼ =
  against last time. Up a dumbbell after a clean session, hold in range or after a near miss,
  down after a miss; a set that hurt never raises a number; a later miss caps an older
  success; Epley only within 3 to 12 reps; a test weight when the next dumbbell is a big jump;
  a one-legged version borrows 0.6 of the two-legged lift, said in its reason.
- **Review caught**, on invented logs: a set that hurt and was short didn't step down; a
  conversion to fewer reps lifted the number past what hurt; a test weight was offered at what
  hurt; a session with no reps logged counted as clean; timed and counted sets converted into
  each other unchecked; ladders couldn't be judged; and a miss at the lightest dumbbell said
  "down a step". All fixed and tested. Left for the sheet: an imported load with an unknown
  count feeding a row whose count it contradicts.
- **Next:** the sheet, which feeds each row's history in, then more borrowing factors.

### madCode's answers on the board words
- **Why:** madCode went through the words cycle 4 couldn't sort, in chat.
- **Shipped:** each answer as a word in the lists, or a rule for words that only mean something
  on certain movements or after certain words. Named in full: 1,276 of Carry's 1,546 rows before,
  1,379 (89%) after; rows with an unknown word: 209 before, 98 after.
- **Learned from the boards:** "anchor" is the move a circuit comes back to between the others,
  not a partner; it changes nothing about the exercise.
- **Review caught:** "switch" as filler made a switch lunge (a jumping lunge) a plain lunge, now
  only "switch alt" is; "with rotation" after a plank or deadbug became a torso rotation; a
  "press" after a Y-raise became a shoulder press (the Y-raise was filed as a lunge); "single arm
  squat to press" lost "single arm" on the press; and a combo's "hands on bosu" overrode a squat's
  own "bosu". All fixed and tested.
- **Changed:** rows with "feet on bosu" now name it, so they are no longer the same exercise as a
  line that only says "bosu".

### Cycle 4: words the boards use
- **Why:** a row with an unknown word gets no number, and 311 of Carry's 1,546 exercise rows
  had one.
- **Shipped:** 22 exercises whose meaning is plain from the boards ("tap squat", "step-out
  squat", "squat jack", "tricep push-up", "windmill"), each its own exercise so it borrows no
  number; "rear foot on bench" as rear foot elevated; "moderate" as a hint; "buy-out" as a label; and "recover when done until
  next round begins" taken off. Named in full: 1,191 rows before, 1,276 (83%) after; rows with an
  unknown word: 311 before, 209 after.
- **Review caught:** "shoulders on bench" read as a flat bench on a press, and "feet in straps"
  as a TRX push-up, which puts hands in the straps; both now stay unknown. Also "band walk"
  filed as a lateral walk, and labels matched inside longer words. All fixed.
- **Left for you:** words whose meaning isn't plain, like "tap" alone, "to stand", "balance",
  and "feet on bench" (which could be either of two climbers). They're listed with their board
  lines in BACKLOG.md.

### Cycle 3: naming the exercise
- **Why:** the number for a row is only as good as knowing which exercise it is; this is where
  Carry turned "floor close grip chest press" into a bench press.
- **Shipped:** identity. Of Carry's 1,546 exercise rows, 1,191 (77%) are named in full; the
  other 355 are "not sure", with the reason: 311 have a word no list holds yet (madCode's
  review list), 34 put two movements side by side ("bench bird dog low row"), and the rest are
  choices, clashes or no movement. A floor close-grip chest press is now its own exercise.
- **Fixed on the way:** four kinds of row were refused wrongly and now read: "pulsing half
  squat" (half is a range, not a tempo), "dumbbell mini band bridge" (a band is worn, not held),
  "tricep extension lying on bench", and "bridge hold with chest press".
- **Review caught**, on the corpus: a combo's implement went to one part only, so the curl in
  "TRX high row to bicep curl" read as a dumbbell curl; "single leg hold with shoulder press"
  read as an isometric press; bare "close" and "narrow" read as a grip on a squat; "dbs" and
  "dumbbells" meant different counts. All fixed and tested. Left for the corpus grade: pairs
  of keys for one exercise ("dumbbell lunge" and "lunge"), and refusals that a richer
  `position` would read; both in the backlog.

### Cycle 2: reading what a line asks for
- **Why:** every number needs the line's reps first, and three traps live here: "12 total" vs
  "6 each" (7), ladders (8), and prose read as an exercise (5).
- **Shipped:** the line reader. On Carry's 919 distinct board lines it reads a scheme from all
  but 9, and those 9 have none ("burpee", "seated low row … until time is called"). It keeps 5
  lines out as instructions or headings ("Goal: match or beat your reps…", a run recap).
- **Review caught**, on the corpus: a trailing "(total)" ignored (trap 7); recap paragraphs
  that start with a number kept as exercises; "45 sec to do 8 x …" losing its reps; rower
  lines ("600 m row") becoming dumbbell rows; bulleted lines losing their scheme; a side lost
  before a timed rest. And on hostile input: a 2 KB line that overflowed the stack, a line of
  commas that took minutes, and numbers too big for an Int. All fixed and tested.

### The app, and it updates itself
- **Why:** madCode asked for automatic updating to be built into the app now.
- **Shipped:** the first Android app (`com.app.spotter`, beside Carry): an icon, a home screen
  with the version to copy, and self-update. Each merge to main publishes a debug build; the
  installed one checks on opening and every three hours, downloads a newer build, checks its
  size and SHA-256 against the feed, and installs it while Spotter isn't on screen, without a
  tap on Android 12 and later. Otherwise a blue box offers it.
- **Review caught:** CI would have failed every run (WorkManager not set up in the test, with
  the run number CI always has); two runs could share one download file, so the checked bytes
  weren't the installed ones; the app could be replaced mid-use when opened during a download;
  three dropped connections blocked a build; on Android 8 to 11 the whole build was downloaded
  every three hours while waiting for a tap; the box didn't appear on the open that found the
  build; and CI could publish an older build over a newer one. All fixed and tested. Left: the
  installer test checks a session is made, not its settings, which only a phone shows.
- **For madCode:** install it once from the link in the README, then allow Spotter to install
  apps when its first update asks. `docs/DEVICE.md` says how to see it working.
- **Built so far:** the design; loads per hand with a count on the rack's uneven steps; the
  starting lists of movements and the words around them.
- **Waiting on you:** nothing.

## Saturday 21 November 2026

### Cycle 1: the starting lists
- **Why:** reading a board line needs to know every word it may hold, and Carry's list had
  variations baked into names and different exercises filed as aliases, which is where the
  mystery numbers came from.
- **Shipped:** 99 movements (true synonyms only, one-legged ones marked) and the closed lists of
  variation words by axis (implement, arms, legs, position, grip, tempo, band, stability,
  direction, hold), connectors, rep-scheme words and filler. A phrase can mean only one thing.
- **Measured:** a longest-phrase-first read of Carry's 1,560 board rows with these lists leaves
  no word over on 79% of rows (96% of words, counting numbers as words). That says the lists
  are wide enough, not that every row is read right; the corpus grade will say that.
- **Review caught:** some lines read fully and wrongly. In the lists: bare "wide" (a stance on
  squats, a grip on curls), "alt" filed as an arm count though it mostly alternates legs,
  "2 dumbbell" missing, aliases that hid a variation (Bulgarian split squat, bare fly, full
  v-up), prone and supine merged, and board text's word joiners and `&amp;`; all fixed. For the
  reader, still to build: two movements side by side with no connector, and "with" before an
  implement; DESIGN.md now lists them.
- **Before this, three scheduled runs built nothing:** they started without push access to the
  repository. The schedule now runs in the setup session, which has it.

### The scorecard's shape
- **Why:** the export has to be what gym-coach's `scorecard.py` grades.
- **Learned:** from the session that wrote it, at madCode's ask: weights are per dumbbell, never
  a sum, compared by their place on the rack. Older history also holds per-dumbbell weights; only
  the count is missing.
- **Shipped:** an imported load with an unknown count now keeps its per-dumbbell weight, so it
  can step on the rack; it still has no total and converts to nothing. DESIGN.md has the
  export's shape.
- **Review caught:** stepping from an unknown count could double a weight if an old goblet "40"
  fed a two-dumbbell row; DESIGN.md now says such a load only feeds rows whose count it can't
  contradict, for the progression work to test.

### Spotter starts
- **Why:** madCode asked for a fresh app beside Carry, from the handoff now in
  [HANDOFF.md](HANDOFF.md), switched to only when it beats Carry on the scorecard.
- **Decided with madCode:** the name Spotter; a Garmin watch for the later watch view, so a
  Connect IQ app; the first run of cycles stops after build steps 1 to 3; the mockups for the
  sheet, "why", log and borrowed-board screens; each logged round starts as a copy of the one
  before.
- **Decided from the corpus:** Carry's reading of its 1,560 board rows drops words it doesn't
  understand on about one row in five and still names a plainer exercise, which is why numbers
  sometimes seemed to come from nowhere. So every word of a line must be accounted for, the
  sheet shows the board's own words, and new words go to a review list madCode answers once.
- **Shipped:** the design, the project's docs and CI, and `Load` and `Rack` in the coach, with
  trap 1 (per hand vs total) as a test.
- **Review caught:** converting 2×25 into one dumbbell gave 1×50, which on a single-arm row is
  twice the weight in one hand. Now the only conversion is a shared goblet dumbbell to two, and
  an imported load with an unknown count has no per-hand weight to step from.
