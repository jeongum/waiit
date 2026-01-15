from flask import Blueprint
from src.controllers.analysis_controller import analysis

# main blueprint to be registered with application
api = Blueprint('api', __name__)

# register user with api blueprint
api.register_blueprint(analysis, url_prefix="/analysis")