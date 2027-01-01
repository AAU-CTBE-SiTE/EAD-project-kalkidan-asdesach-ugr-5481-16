# Defense notes

## Slides (7)
1. Problem and roles  2. Architecture  3. Security (RS256, roles)  4. Booking rules and double booking
5. Assistant with tools  6. Docker, CI, tracing  7. Trade-offs and what is next

## Demo (about 7 minutes)
Guest registers, searches, books. Receptionist confirms, checks in, checks out. Admin edits a room type.
Assistant answers a question. Show the booking trace in Jaeger. Change max-nights live.

## Trade-offs to explain
Database per service: independent, but no joins. Small local model: private and free, less accurate.
Token in sessionStorage: simple, but readable by injected scripts. One Dockerfile for the Java services: less repetition.

## Practice without AI (5-10 minutes each)
1. Change the chat message limit from 500 to 300.
2. Let a receptionist add amenities.
3. Add a minimum of 2 guests rule for one test and make it pass.