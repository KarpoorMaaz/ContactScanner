import mysql.connector

def get_connection():
    return mysql.connector.connect(
        host="localhost",
        user="root",
        password="NewPassword123",
        database="contact_repository"
    )

def get_db_connection():
    return get_connection()