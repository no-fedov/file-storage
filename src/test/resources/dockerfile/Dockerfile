FROM liquibase/liquibase:5.0
COPY ./db/changelog/ /liquibase/changelog
RUN lpm add postgresql --global
