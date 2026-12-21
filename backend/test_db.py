from database import engine

try:
    with engine.connect() as connection:
        print("AirProp PostgreSQL Connected Successfully!")
except Exception as e:
    print("Database Connection Failed:", e)
    