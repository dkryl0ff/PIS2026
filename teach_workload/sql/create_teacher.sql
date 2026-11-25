CREATE TABLE IF NOT EXISTS teacher (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    last_name varchar(50) NOT NULL,
    first_name varchar(50) NOT NULL,
    patronymic varchar(50) NOT NULL,
    birth_date date NOT NULL,
    academic_degree varchar(150) NOT NULL,
    administrative_position varchar(150) NOT NULL,
    experience_years integer NOT NULL CHECK (experience_years >= 0),
    phone varchar(16) NOT NULL UNIQUE,
    email varchar(254) NOT NULL
);
