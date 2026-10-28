# Dashboard: badges, ranks, player cards (proposal, not built)

`dashboard_mockup.png` beside this file: the bulletin board redrawn from the boss ledger's `stats.json` (real standings, default skins for
faces; the board draws real ones). Data for all of it already exists (`BossLedger.Summary`) except where marked *new*.

## The board (8 x 5 blocks, no click)

- **Champion**: the hologram of rank 1 (by badge score), their score, badge cabinet (one star per tier with counts), first bloods,
  assists, and gold/silver/bronze solo medals.
- **Leaderboard**: ranks 1-4, big rank numeral, face, name, score and a bar against the leader's, stars by tier, first blood, assists, medals.
- **Records**: every boss's fastest solo, highest tier first, holder's face and time; pages turn every 7 s.
- **Ticker** *new*: the last few events (records taken, solos, first kills, abandoned fights) scrolling under the board.

## Player card

Look at a name on the board (or right-click it): kills, solos, records, first blood, assists, bosses beaten of the roster; the badge
cabinet; favourite prey; fastest Elite+ solo; the next sealed Mythic; fights abandoned *new*; medals.

## Later

- **Titles** earned from the ledger, shown on the card only (not over heads): Apex Hunter (every Apex boss), Mythic Slayer, Pioneer
  (10 first bloods), Lone Wolf (25 solos), Shield-Brother (25 assists).
- **Weekly board** *new*: the same ranks over the last 7 days, so a new player can top something.
- **Rival line**: "2.1 s behind mysteriousmex21's Wither record" on your own card.
- **Deaths and abandon counts** per boss (the ledger keeps deaths per fighter from now on): a "nemesis" boss on each card.
- **Bounty boss of the day**: one boss worth double score for 24 h, shown on the board.
- The website shows the same badges, ranks and medals from `stats.json` (`live.py` already passes them as `badges` on each player).
