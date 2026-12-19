# Monthly Bible questions

Each month a new set of Bible questions can reach every install **without a new
build**. The app (0.1.3 and later) reads
`shared/src/commonMain/composeResources/files/quiz/monthly.json` from `main` on
GitHub once per launch, keeps the last good copy for offline use, and lists the
sets under **Quizzes → Monthly Bible questions**, newest month first.

## Adding a month

1. Add a set to `sets` in `monthly.json` (format below).
2. Raise `"updated"` to the current time. Installs only take a copy that is
   newer than theirs, so forgetting this means nobody sees the new set.
3. Run `python3 tools/validate_monthly_quiz.py`. It must report 0 errors.
4. Commit and push to `stage` and `main`. Sets go live when the change reaches `main`.

Do not change a set's `id` after it has been published, because best scores are
stored under it. To withdraw a set, delete it from the file and raise `updated`.

## Format

```json
{
  "schemaVersion": 1,
  "updated": "2027-01-01T08:00:00Z",
  "sets": [
    {
      "id": "2027-01",
      "month": "2027-01",
      "title": { "ta": "ஜனவரி 2027 விவிலியக் கேள்விகள்", "en": "Bible questions, January 2027" },
      "source": { "ta": "…", "en": "From …, January 2027" },
      "questions": [
        {
          "q": { "ta": "…", "en": "Who was swallowed by a great fish?" },
          "options": { "ta": ["…", "…", "…", "…"], "en": ["Jonah", "Elijah", "Daniel", "Amos"] },
          "answer": 0,
          "fact": { "ta": "…", "en": "Jonah prayed from the belly of the fish for three days." },
          "ref": "Jon 2:1"
        }
      ]
    }
  ]
}
```

* `title` is optional. Without it the card shows the month in the reader's
  language, for example "January 2027".
* `source` is optional. It is a credit line shown under the title.
* `options` takes 2 to 5 choices and must list them in the **same order in
  every language**. `answer` is the index of the right one, counting from 0.
  The app shuffles the choices when it shows them.
* `fact` and `ref` are optional. After an answer the app shows them as
  "fact · ref".
* A language that is missing falls back to English, then to Tamil. A set
  written only in Tamil is therefore shown in Tamil to everyone. Translate it
  into English at least, and into all nine languages if possible.
* Questions with open answers in the book need three plausible wrong answers
  written for them. Check every answer against the Bible before publishing.

## Permission

The questions are the author's own work. Keep her written OK, and the
publisher's if the book or magazine has one, before publishing a set. Credit
them in `source`.
