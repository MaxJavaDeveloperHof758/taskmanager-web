CREATE TABLE IF NOT EXISTS tasks(
    id SERIAL PRIMARY KEY ,
    title varchar(255) NOT NULL ,
    description varchar(255) NOT NULL ,
    dueDate TIMESTAMP NOT NULL ,
    priority VARCHAR(10) CHECK ( priority IN ('HIGH','MEDIUM','LOW') ),
    is_completed BOOLEAN DEFAULT FALSE,
    reminder TIMESTAMP,
    assignee_email VARCHAR(255) NOT NULL,
    reminder_sent BOOLEAN DEFAULT false
    );
