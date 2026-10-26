# Postman local API flow

1. Start Docker Compose with Kafka and PostgreSQL.
2. Start Identity on port `8081` and Profile on port `8082`, both with the `local` Spring profile.
3. In Postman, choose **Import** and select `Nearby-Hobbies-Identity-Local.postman_collection.json`.
4. Run requests 1 through 8 for the adult flow. The collection creates a unique account, stores its access token, creates the profile, browses the hobby catalog, and saves then reads interests.
5. Run requests 9 through 12 for the teen flow. The local guardian approval token is exposed only by the local profile.

The collection uses fictional test data. Discovery and Connection APIs are not implemented yet.
