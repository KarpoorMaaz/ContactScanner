from db import get_connection

def save_contact(name, email, phone, organization):
    conn = get_connection()
    cursor = conn.cursor()

    query = """
    INSERT INTO resource_persons (name, email, phone, organization)
    VALUES (%s, %s, %s, %s)
    ON DUPLICATE KEY UPDATE
        phone = VALUES(phone),
        organization = VALUES(organization)
    """

    cursor.execute(query, (name, email, phone, organization))
    conn.commit()

    cursor.close()
    conn.close()