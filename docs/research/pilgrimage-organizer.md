# Pilgrimage organizer: idea and build plan

Written 20 December 2026. Stage 1 is built (Explore → Pilgrimages). Stages 2 and 3 are not.

## The idea

People choose a holy place, plan the journey, invite others, and stay together in the app before and during
the pilgrimage. Cathopedia **helps people organise**. It does not sell trips and never handles money.

That line matters. Selling or combining travel services makes you a travel organiser, with registration,
insurance and a financial guarantee. Helping a parish share its plan should not, but a lawyer must confirm it.

## What people would do

1. **Choose a place.** Open Lourdes, Fatima, Assisi or any shrine already in the app and tap "Plan a pilgrimage".
2. **Make the plan.** Dates, stops for each day, Mass times, prayers, a packing list and notes.
3. **Invite.** Share a link or a QR code with the family or the parish.
4. **Coordinate.** Everyone sees the same plan. The leader posts announcements, people say if they are coming,
   and the group shares its prayer intentions.
5. **Go.** The day's programme works offline, with prayers, the Rosary and the Stations one tap away.
6. **Find others.** Later: a public list of pilgrimages to join, posted by parishes and dioceses.

## Build it in three stages

Each stage is useful alone, so you can stop after any of them.

### Stage 1: My pilgrimage (no server, no accounts)

| Part | What it does |
|---|---|
| Plan | Place, dates, and a programme for each day |
| Places | The shrines, apparitions and miracles already in the app, plus your own stops |
| Prayer | A prayer, novena or reading attached to a day; the novena tracker can end on arrival |
| Packing list | Ready-made, and editable |
| Nearby Mass | Opens the Mass finder at each stop |
| Reminders | Uses the reminder system that now exists |
| Share a copy | Sends the plan as a file. The other person gets their own copy, and it does not update |

- Cost: nothing to run. Privacy stays as it is today: everything on the phone.
- Build: two new database tables (pilgrimage, stop), four or five screens, strings in 9 languages.

### Stage 2: Groups (needs a server and accounts)

Invite-only. No strangers, no public content.

- **Joining:** link or QR code. Sign in with Apple, Google or an email code, so there are no passwords to keep.
- **Roles:** leader, helper, pilgrim.
- **Shared:** the plan, announcements, who is coming, group intentions, the meeting point.
- **Not shared:** passport details, health details, live location, payments.
- **No open chat at first.** Announcements with short replies need far less moderation. Groups already have WhatsApp.
- **Offline:** the phone keeps the last copy and updates when there is a connection.

Service: **Firebase (Firestore and sign-in)**, under the Google account already used for Itinera, so there is no
$25 a month to pay. Cathopedia gets **its own Firebase project**, not Itinera's:

- The free quota counts per project, so neither app uses up the other's.
- Belonging to a pilgrimage reveals belief, so this data should not sit beside travel data.
- Access rules, users and account deletion stay simple: one project, one app.

Free each day, per project: 50,000 reads, 20,000 writes, 20,000 deletes. Also 1 GiB stored, 10 GiB sent out a
month, sign-in for up to 50,000 people a month, and unlimited push messages. Past those limits the free plan stops
serving until the next day; it does not send a bill. Choose an EU location when creating the database: it cannot be
changed later.

Sending a push when the leader posts needs a small server. Firebase's own (Cloud Functions) needs the paid-as-used
plan; Itinera's Cloudflare worker shows a way that does not. Code to reuse from Itinera: the Firebase library, Google
sign-in, invite links, and the owner / editor / viewer access rules.

Main collections: `profile`, `pilgrimage`, `member` (role, coming or not), `stop`, `announcement`, `intention`, `report`.
The rule on every one: only members of a pilgrimage can read it, and only its leader can change it.

### Stage 3: Public pilgrimages

- Parishes, dioceses and shrines post a pilgrimage; people search by place, date and language.
- Each organiser is **checked by a person** before the listing appears.
- "Join" opens the organiser's own website or contact. Booking and payment stay with them.
- Needs someone to handle reports every day. This is the real cost, more than the server.

## Rules to respect

| Subject | What it means for us |
|---|---|
| **Travel law (EU)** | Package rules do not cover packages offered occasionally, without profit, to a limited group. The directive was revised in 2026, so check the final text. |
| **Travel law (France)** | Travel organisers must register with Atout France. Non-profit associations have exemptions; I found nothing official about pilgrimages. **Ask a lawyer before stage 3.** |
| **Religion is sensitive data (GDPR, Article 9)** | Once data leaves the phone, membership of a pilgrimage reveals belief. It needs clear, separate consent, plus export and deletion. |
| **Apple, shared content (1.2)** | A filter, a report button, blocking, and a published contact. Applies from stage 2. |
| **Apple, accounts (5.1.1(v))** | People must be able to delete their account inside the app. |
| **Children** | Adults only for accounts; a parent or leader adds children as a number, with no names. |
| **Store forms** | Privacy policy, Apple privacy label and Play data safety form all change at stage 2. |

## Recommendation

Let one real parish group try **stage 1**. If they ask to plan together, build stage 2 with them.
Leave stage 3 until a parish or diocese agrees to help with checking organisers.

## Decisions for you

1. Create the Firebase project for Cathopedia (you accept Google's terms), free plan, EU location.
2. Groups in 0.1.4, or in a later version? They change the privacy policy and both store privacy forms.
3. Who would check organisers and handle reports in stage 3?
4. Which parish could test it?

## Sources

- EU package travel: [European Parliament summary](https://oeil.europarl.europa.eu/oeil/en/procedure-document-summary/pdf?id=1892158),
  [European Commission, 28 May 2026](https://commission.europa.eu/news-and-media/news/package-travel-stronger-rights-travellers-and-simpler-rules-travel-industry-2026-05-28_en)
- France: [Atout France](https://www.atout-france.fr/fr/print/pdf/node/240),
  [ministerial answer on associations](https://www.assemblee-nationale.fr/dyn/14/questions/QANR5L14QE49663.pdf)
- Apple: [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/),
  [account deletion](https://developer.apple.com/help/app-review/guideline-reference/5-1-1-account-deletion/)
- GDPR: [Article 9](https://www.legislation.gov.uk/eur/2016/679/article/9/adopted/data.html)
- Server cost, read 20 December 2026: [Firebase pricing](https://firebase.google.com/pricing),
  [Firestore quotas](https://firebase.google.com/docs/firestore/quotas)
