CREATE DATABASE IF NOT EXISTS interview_prep;
USE interview_prep;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  created_at DATETIME(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS resumes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  extracted_text LONGTEXT,
  education VARCHAR(1000),
  uploaded_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_resumes_users FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS skills (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  resume_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  category VARCHAR(255),
  CONSTRAINT fk_skills_resumes FOREIGN KEY (resume_id) REFERENCES resumes(id)
);

CREATE TABLE IF NOT EXISTS interviews (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  role_name VARCHAR(255) NOT NULL,
  difficulty VARCHAR(30) NOT NULL,
  started_at DATETIME(6) NOT NULL,
  completed_at DATETIME(6),
  CONSTRAINT fk_interviews_users FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS questions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  interview_id BIGINT,
  type VARCHAR(30) NOT NULL,
  prompt VARCHAR(1000) NOT NULL,
  expected_keywords VARCHAR(1000),
  answer LONGTEXT,
  score INT,
  feedback VARCHAR(1500),
  CONSTRAINT fk_questions_interviews FOREIGN KEY (interview_id) REFERENCES interviews(id)
);

CREATE TABLE IF NOT EXISTS interview_results (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  interview_id BIGINT NOT NULL UNIQUE,
  average_score INT NOT NULL,
  technical_score INT NOT NULL,
  communication_score INT NOT NULL,
  relevance_score INT NOT NULL,
  strong_areas VARCHAR(1500),
  weak_areas VARCHAR(1500),
  summary_feedback VARCHAR(2000),
  created_at DATETIME(6),
  CONSTRAINT fk_results_interviews FOREIGN KEY (interview_id) REFERENCES interviews(id)
);

CREATE TABLE IF NOT EXISTS recommendations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  topic VARCHAR(255),
  message VARCHAR(1200),
  priority VARCHAR(255),
  created_at DATETIME(6),
  CONSTRAINT fk_recommendations_users FOREIGN KEY (user_id) REFERENCES users(id)
);
