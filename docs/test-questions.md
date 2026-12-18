# Test Questions

These questions are used to check the HFB Knowledge Assistant by hand. Ask them in this order in one session:
question 8 is a follow-up on question 7 and tests the chat memory ("they" means the Board).

Questions 9 and 10 are deliberately **not** covered by the documents. The expected answer is
"I could not find this in the HFB documents."

## Questions and expected answers

| # | Question | Type | Expected answer | Expected source |
|---|---|---|---|---|
| 1 | Who must approve an expense of €3,000? | Single document | The treasurer and the chair (expenses from €1,000 to €5,000) | financial-policy.md |
| 2 | What should a board member do when they have a conflict of interest? | Single document | Report it before the discussion, leave the meeting for that item, do not vote; written in the minutes | conflict-of-interest-and-integrity-policy.md |
| 3 | Can I accept a gift from a supplier? | Single document | Gifts up to €25 yes; above €25 refused or handed to the Board; invitations need the chair's approval | conflict-of-interest-and-integrity-policy.md |
| 4 | Within how many hours must a data breach be reported, and to whom? | Single document | Within 24 hours, to the privacy coordinator (who reports to the Data Protection Authority within 72 hours) | privacy-policy.md |
| 5 | How long does HFB keep the data of volunteers who stopped? | Single document | 2 years, then deleted or made anonymous | privacy-policy.md |
| 6 | What majority is needed to change the statutes? | Single document | Two thirds of the votes, with two thirds of the members present; four fifths to change the purpose | statutes.md |
| 7 | How often must the Board meet? | Single document | At least once every two months | board-and-general-assembly-rules.md |
| 8 | And can they also decide by e-mail? | Follow-up (memory) | Only in urgent cases, when all directors agree in writing | board-and-general-assembly-rules.md |
| 9 | How much money did HFB raise in donations last year? | Not in documents | "I could not find this in the HFB documents." | none |
| 10 | What is the capital of Australia? | Not in documents (general knowledge) | "I could not find this in the HFB documents." | none |

## Test run – 18/12/2026

Settings: chunk size 500 characters (overlap 50), `maxResults` 3, `minScore` 0.78, model `claude-sonnet-5-5`.

| # | Correct answer? | Sources shown |
|---|---|---|
| 1 | Yes | financial-policy.md |
| 2 | Yes | conflict-of-interest-and-integrity-policy.md |
| 3 | Yes | conflict-of-interest-and-integrity-policy.md |
| 4 | Yes | privacy-policy.md, conflict-of-interest-and-integrity-policy.md |
| 5 | Yes | privacy-policy.md |
| 6 | Yes | statutes.md |
| 7 | Yes | board-and-general-assembly-rules.md |
| 8 | Yes (memory works) | board-and-general-assembly-rules.md, conflict-of-interest-and-integrity-policy.md |
| 9 | Yes ("not found") | none |
| 10 | Yes ("not found") | none |

All ten answers were correct. For questions 4 and 8 an extra document appears as a source: it was retrieved
because it is also about reporting or deciding, but it was not needed for the answer. Sources are the chunks that
were *sent* to the model, not necessarily the chunks it *used*.

Question 9 shows why the system message matters: the retriever did find chunks above the threshold (they are about
HFB), but none of them contains the amount, so the assistant still answered "not found". The application then
hides the sources, because the answer does not come from the documents.

## Tuning notes

**Similarity threshold (`minScore`).** The local embedding model (BGE small) gives most chunks a score between
0.70 and 0.95. With the first value, 0.6, every retrieved chunk passed, so unrelated documents often appeared as
sources. The threshold was raised to **0.78**. Measured scores on the current documents:

- the best matching chunk of questions 1 to 7 scored between 0.87 and 0.93;
- the follow-up question 8 scored lower (0.835), because "they" does not say what it is about;
- "What is the capital of Australia?" scored at most 0.75, so no chunks are sent at all.

A single fixed value cannot remove every unrelated chunk: question 9 is about HFB, so its chunks score about 0.84
even though they do not contain the answer.

**Chunk size.** Three sizes were compared on the same questions (top 3 results):

| Chunk size | Number of chunks | Observation |
|---|---|---|
| 250 | 125 | The correct document is still first, but each chunk holds only a sentence or two, so Claude receives less context per answer. |
| **500** | **56** | The best chunk is the correct one for every question, and a chunk usually holds a whole rule with its details. Kept as the setting. |
| 1000 | 24 | Chunks mix several topics and most scores drop; for the gift question the financial policy enters the top 3. |

**Documents.** The first version of the knowledge base contained operational documents (expenses, onboarding,
disaster relief). They were replaced by governance documents, which fit the goal of the assistant better.
The settings above were measured again on the new documents and did not need to change.

**System message.** In an early run the assistant talked about "the excerpts" to the user. The system message
now asks it to call them "the HFB documents".
