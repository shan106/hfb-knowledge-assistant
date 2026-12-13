# Test Questions

These questions are used to check the HFB Knowledge Assistant by hand. Ask them in this order in one session:
question 8 is a follow-up on question 7 and tests the chat memory.

Questions 9 and 10 are deliberately **not** covered by the documents. The expected answer is
"I could not find this in the HFB documents."

## Questions and expected answers

| # | Question | Type | Expected answer | Expected source |
|---|---|---|---|---|
| 1 | How much do I get back per kilometre when I use my own car? | Single document | €0.40 per km; parking reimbursed, fines never | expense-reimbursement-procedure.md |
| 2 | What should I do if I lost a receipt? | Single document | Lost receipt declaration in the portal, max once per quarter, max €25 | expense-reimbursement-procedure.md |
| 3 | Can I accept a gift from a beneficiary? | Two documents | Only gifts up to €25; money is handled as a donation | volunteer-code-of-conduct.md (+ donation-handling-policy.md) |
| 4 | Within how many hours must I report a safeguarding concern, and to whom? | Single document | Within 24 hours, to the safeguarding focal point | volunteer-code-of-conduct.md |
| 5 | Which trainings do I need before I can join a disaster relief deployment, and who pays for them? | Two documents | First Aid, Deployment Readiness training (and onboarding); HFB pays | volunteer-onboarding-guide.md, disaster-relief-deployment-protocol.md |
| 6 | Can I donate used mattresses to HFB? | Single document | No, used mattresses are never accepted | donation-handling-policy.md |
| 7 | When does the onboarding session take place and how long does it last? | Single document | First Saturday of every month, 3 hours | volunteer-onboarding-guide.md |
| 8 | And who will be my buddy, and for how long? | Follow-up (memory) | An experienced volunteer, during the first three activities | volunteer-onboarding-guide.md |
| 9 | What is the address of the HFB office in Brussels? | Not in documents | "I could not find this in the HFB documents." | none |
| 10 | What is the capital of Australia? | Not in documents (general knowledge) | "I could not find this in the HFB documents." | none |

## Test run – 13/12/2026

Settings: chunk size 500 characters (overlap 50), `maxResults` 3, `minScore` 0.78, model `claude-sonnet-5-5`.

| # | Correct answer? | Sources shown |
|---|---|---|
| 1 | Yes | expense-reimbursement-procedure.md |
| 2 | Yes | expense-reimbursement-procedure.md |
| 3 | Yes | volunteer-code-of-conduct.md, donation-handling-policy.md |
| 4 | Yes | volunteer-code-of-conduct.md, volunteer-onboarding-guide.md |
| 5 | Yes | volunteer-onboarding-guide.md, disaster-relief-deployment-protocol.md, expense-reimbursement-procedure.md |
| 6 | Yes | donation-handling-policy.md, volunteer-onboarding-guide.md |
| 7 | Yes | volunteer-onboarding-guide.md, expense-reimbursement-procedure.md |
| 8 | Yes (memory works) | volunteer-onboarding-guide.md |
| 9 | Yes ("not found") | none |
| 10 | Yes ("not found") | none |

All ten answers were correct. The sources sometimes include one extra document that was retrieved but not
needed for the answer (questions 5, 6 and 7). Sources are the chunks that were *sent* to the model, not
necessarily the chunks it *used*.

## Tuning notes

**Similarity threshold (`minScore`).** The local embedding model (BGE small) gives most chunks a score between
0.70 and 0.95. With the first value, 0.6, every retrieved chunk passed, so unrelated documents often appeared as
sources. Measured scores for the test questions:

- the best matching chunk of every HFB question scored between 0.81 and 0.93;
- clearly unrelated chunks scored lower, for example 0.775 (expenses for the photo question) and at most 0.73 for
  "What is the capital of Australia?".

The threshold was therefore raised to **0.78**. A single fixed value cannot remove every unrelated chunk: some
unrelated chunks score up to 0.85, higher than some relevant ones.

**Chunk size.** Three sizes were compared on the same questions (top 3 results):

| Chunk size | Number of chunks | Observation |
|---|---|---|
| 250 | 130 | Information is split over many small chunks; for question 5 the deployment protocol dropped out of the top 3. |
| **500** | **51** | The best chunk is the correct one for every question. Kept as the setting. |
| 1000 | 25 | Chunks mix several topics, all scores drop, and for question 8 the wrong document scored highest. |

**System message.** In an early run the assistant talked about "the excerpts" to the user. The system message
now asks it to call them "the HFB documents".
