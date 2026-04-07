import mysql.connector
import os


def get_connection():
    return mysql.connector.connect(
        host=os.environ.get("DB_HOST", "localhost"),
        user=os.environ.get("DB_USER", "root"),
        password=os.environ.get("DB_PASSWORD", "NewPassword123"),
        database=os.environ.get("DB_NAME", "contact_repository")
    )


def get_db_connection():
    return get_connection()
