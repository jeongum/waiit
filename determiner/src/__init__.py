from dotenv import load_dotenv
from flask import Flask

app = Flask(__name__)

load_dotenv()

# import api blueprint to register it with app
from src.routes import api
app.register_blueprint(api, url_prefix="/api")
