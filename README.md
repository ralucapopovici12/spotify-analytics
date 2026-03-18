#  Spotify Analytics Engine

This is a high-performance **RESTful API** built with **Spring Boot 3** that automates the process of music data collection and analysis. It transforms raw data from the Spotify Web API into structured relational insights.

##  Key Technical Concepts
* **N-Tier Architecture**: Separation of concerns using Controller, Service, and Repository layers.
* **OAuth2 Integration**: Secure communication with Spotify API using Client Credentials Flow.
* **Data Transformation**: Implementation of **DTOs** and **Jackson Annotations** (`@JsonInclude`) to provide clean, production-ready JSON responses.
* **Advanced SQL**: Custom query implementation for fuzzy search and relational data mapping (Artist -> Album -> Track).
* **Reactive-style Logging**: Integration of **SLF4J/Lombok** for traceable and professional application monitoring.

##  Analytics Features
* **Album Profiling**: Calculates total duration and explicit track ratios using Java Streams.
* **Sync Engine**: Idempotent data ingestion that prevents duplicates in the PostgreSQL database.
* **Discovery**: Search functionality to find specific tracks across multiple synced artists.
