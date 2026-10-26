# Postman local API flow

1. Start Docker Compose with Kafka and PostgreSQL.
2. Start Identity on port `8081` with `SPRING_PROFILES_ACTIVE=local`, then Profile on `8082`, then Discovery on `8083`. Start Identity and Profile first so they create the Kafka topics Discovery consumes.
3. Import `Nearby-Hobbies-Identity-Local.postman_collection.json` into Postman.
4. Requests 1–8 create an adult account, save the token, create the user's profile, and select interests.
5. Requests 9–12 exercise the local teen guardian approval flow.
6. Requests 13–18 set up a second nearby adult test profile, save locations for both adults, and search for badminton players. After requests 13–16, wait a few seconds for the outbox publishers and Kafka consumers to update Discovery's projection before running requests 17–18.

The Discovery defaults cap CHILD at 2 km, TEEN at 5 km, and ADULT/SENIOR at 10 km. The search returns only active, discoverable users in the same age band, and returns approximate distance bands rather than coordinates. Use fictional test data and sample coordinates only. Connection blocks and reports are not yet integrated.
