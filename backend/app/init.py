# app/__init__.py
import os
from flask import Flask
from flask_sqlalchemy import SQLAlchemy
from flask_migrate import Migrate
from flask_cors import CORS

db = SQLAlchemy()
migrate = Migrate()

def create_app(config_object=None):
    app = Flask(__name__, instance_relative_config=False)

    # Simple config, override with environment variables as needed
    app.config.setdefault("SQLALCHEMY_DATABASE_URI", os.environ.get("DATABASE_URL", "sqlite:///contacts.db"))
    app.config.setdefault("SQLALCHEMY_TRACK_MODIFICATIONS", False)
    app.config.setdefault("MAX_CONTENT_LENGTH", 10 * 1024 * 1024)  # 10 MB max upload

    db.init_app(app)
    migrate.init_app(app, db)
    CORS(app, origins="*")  # restrict in production

    # Register blueprints or routes
    from .routes import bp as routes_bp
    app.register_blueprint(routes_bp)

    return app