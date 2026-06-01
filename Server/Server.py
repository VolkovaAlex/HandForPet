import serial
import threading
import sys  # Для sys.exit

from flask import Flask, request, jsonify, make_response
from flask_sqlalchemy import SQLAlchemy
from flask_migrate import Migrate
from werkzeug.security import generate_password_hash, check_password_hash
from flask_jwt_extended import create_access_token, jwt_required, JWTManager, get_jwt_identity
import datetime
import time  # Для работы с serial

# ... (импорты serial, threading, sys) ...

# --- Настройки Последовательного Порта ---
SERIAL_PORT = 'COM6'  # Убедись, что это правильный порт
BAUD_RATE = 9600
SERIAL_TIMEOUT = 1.0  # Таймаут для чтения

# --- Переменные для работы с портом ---
ser = None
lock = threading.Lock()  # Для безопасного доступа к порту из разных потоков
app = Flask(__name__)

# --- JWT Настройки ---
app.config["JWT_SECRET_KEY"] = "super-secret"  # Измени на реальный секретный ключ
app.config["JWT_ACCESS_TOKEN_EXPIRES"] = datetime.timedelta(hours=1) # Время жизни токена
jwt = JWTManager(app)

# --- Настройки SQLAlchemy ---
app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///users.db' # Или другая БД
db = SQLAlchemy(app)
migrate = Migrate(app, db)


# --- Модель пользователя ---
class User(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    username = db.Column(db.String(80), unique=True, nullable=False)
    password_hash = db.Column(db.String(128))

    def set_password(self, password):
        self.password_hash = generate_password_hash(password)

    def check_password(self, password):
        return check_password_hash(self.password_hash, password)

# --- API Эндпоинты для авторизации ---

@app.route('/register', methods=['POST'])
def register():
    data = request.get_json()
    username = data.get('username')
    password = data.get('password')

    if not username or not password:
        return jsonify({"error": "Username and password are required"}), 400

    if User.query.filter_by(username=username).first():
        return jsonify({"error": "User already exists"}), 409

    new_user = User(username=username)
    new_user.set_password(password)
    db.session.add(new_user)
    db.session.commit()
    return jsonify({"message": "User registered successfully"}), 201

@app.route('/login', methods=['POST'])
def login():
    data = request.get_json()
    username = data.get('username')
    password = data.get('password')

    user = User.query.filter_by(username=username).first()
    if user and user.check_password(password):
        access_token = create_access_token(identity=username)
        return jsonify(access_token=access_token), 200
    else:
        return jsonify({"error": "Invalid credentials"}), 401

# --- Защищенные эндпоинты ---
 # Эта декорация проверяет токен
#def get_status():
    # ... (код получения статуса, как раньше) ...

# ... (импорты, Flask, SQLAlchemy, User модель) ...

# --- Модель устройства ---
class Device(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    device_uuid = db.Column(db.String(36), unique=True, nullable=False)  # UUID для идентификации
    name = db.Column(db.String(80), nullable=True)
    user_id = db.Column(db.Integer, db.ForeignKey('user.id'), nullable=False)
    user = db.relationship('User', backref=db.backref('devices', lazy=True))

    # Настройки для конкретного устройства (порт, скорость)
    serial_port = db.Column(db.String(50))
    baud_rate = db.Column(db.Integer)

    def __repr__(self):
        return f'<Device {self.name} ({self.device_uuid})>'


# --- API для управления устройствами ---

@app.route('/devices', methods=['POST'])  # Добавление нового устройства
@jwt_required()
def add_device():
    current_user_id = User.query.filter_by(username=get_jwt_identity()).first().id
    data = request.get_json()
    device_uuid = data.get('device_uuid')  # Получаем UUID устройства
    device_name = data.get('name')
    serial_port = data.get('serial_port')
    baud_rate = data.get('baud_rate')

    if not device_uuid or not serial_port or not baud_rate:
        return jsonify({"error": "Device UUID, serial port, and baud rate are required"}), 400

    new_device = Device(device_uuid=device_uuid, name=device_name, user_id=current_user_id,
                        serial_port=serial_port, baud_rate=baud_rate)
    db.session.add(new_device)
    db.session.commit()
    return jsonify({"message": "Device added successfully"}), 201


@app.route('/devices', methods=['GET'])  # Получение списка устройств пользователя
@jwt_required()
def get_devices():
    current_user = User.query.filter_by(username=get_jwt_identity()).first()
    if not current_user:
        return jsonify({"error": "User not found"}), 404

    user_devices = []
    for device in current_user.devices:
        user_devices.append({
            "uuid": device.device_uuid,
            "name": device.name,
            "serial_port": device.serial_port,
            "baud_rate": device.baud_rate
        })
    return jsonify(user_devices), 200


# --- Изменение существующих эндпоинтов ---
@app.route('/device/<string:device_uuid>/status', methods=['GET'])
@jwt_required()
def get_device_status(device_uuid):
    # 1. Проверяем, принадлежит ли устройство пользователю
    current_user = User.query.filter_by(username=get_jwt_identity()).first()
    device = Device.query.filter_by(device_uuid=device_uuid, user_id=current_user.id).first()

    if not device:
        return jsonify({"error": "Device not found or access denied"}), 404

    # 2. Подключаемся к этому устройству (динамически)
    # Тут нужно более сложная логика, так как у нас один ser объект, а устройств может быть много.
    # Можно сделать пул соединений, или просто открывать/закрывать.
    # Пока что, для простоты, предположим, что мы работаем с одним устройством,
    # чьи настройки хранятся в device_uuid, который мы передаем.
    # В реальной системе, нужно будет управлять несколькими `serial.Serial` объектами
    # или использовать асинхронные библиотеки.

    # Для начала, просто отправим команду, предполагая, что ser_obj уже настроен для этого device_uuid
    # (это самая сложная часть, которую нужно будет переделать)

    arduino_response = send_arduino_command_with_ack("GET_STATUS", device_uuid=device_uuid)  # Передаем UUID
    # ... (парсинг ответа и возврат jsonify(device_status)) ...
    return jsonify(device_status)  # Пока отдаем общий статус


@app.route('/device/<string:device_uuid>/control', methods=['POST'])
@jwt_required()
def control_device_by_uuid(device_uuid):
    current_user = User.query.filter_by(username=get_jwt_identity()).first()
    device = Device.query.filter_by(device_uuid=device_uuid, user_id=current_user.id).first()

    if not device:
        return jsonify({"error": "Device not found or access denied"}), 404

    data = request.get_json()
    app_command = data.get('command')
    # ... (логика определения arduino_command, как раньше) ...

    arduino_command = ""
    # Отправляем команду, предполагая, что ser_obj настроен для этого device_uuid
    response = send_arduino_command_with_ack(arduino_command, device_uuid=device)
    # ... (парсинг ответа и возврат jsonify) ...
    return jsonify({"message": f"Command '{app_command}' for device {device_uuid} processed."}), 200
# ... (init_db, connect_arduino, etc.) ...


def connect_arduino():
    """Пытается подключиться к Arduino."""
    global ser
    try:
        with lock:  # Используем блокировку для безопасного открытия
            ser = serial.Serial(SERIAL_PORT, BAUD_RATE, timeout=SERIAL_TIMEOUT)
        time.sleep(2)  # Даем Arduino время для инициализации
        print(f"Успешно подключено к Arduino на порту {SERIAL_PORT}")

        # Попробуем получить начальное состояние от Arduino
        initial_response = send_arduino_command_with_ack("GET_STATUS")
        if initial_response:
            print(f"Initial Arduino status: {initial_response}")
        else:
            print("Could not get initial status from Arduino.")

        return True
    except serial.SerialException as e:
        print(f"Ошибка подключения к Arduino: {e}")
        ser = None
        return False


def disconnect_arduino():
    """Закрывает последовательный порт."""
    global ser
    with lock:
        if ser and ser.is_open:
            ser.close()
            print("Последовательный порт закрыт.")
            ser = None


# --- Функции для отправки и получения с подтверждением ---

def send_arduino_command_with_ack(command_to_send, expected_ack_prefix="OK", timeout=2.0):
    """
    Отправляет команду на Arduino и ждет подтверждения (ACK)
    Возвращает полный ответ от Arduino или None, если таймаут.
    """
    if not ser or not ser.is_open:
        print("Error: Serial port is not open.")
        return None

    with lock:  # Захватываем блокировку перед работой с портом
        try:
            full_command = (command_to_send + '\n').encode('utf-8')
            ser.write(full_command)
            print(f"Sent to Arduino: {command_to_send}")

            # Ждем подтверждения (ACK)
            start_time = time.time()
            while time.time() - start_time < timeout:
                if ser.in_waiting > 0:
                    line = ser.readline().decode('utf-8').strip()
                    if line.startswith(expected_ack_prefix):
                        print(f"Received ACK for '{command_to_send}': {line}")
                        # Теперь прочитаем остаток ответа, если он есть
                        response_lines = [line]
                        while ser.in_waiting > 0:
                            response_lines.append(ser.readline().decode('utf-8').strip())
                        return "\n".join(response_lines)  # Возвращаем все, что пришло после ACK
                    elif line.startswith("ERROR:"):  # Если Arduino вернул ошибку
                        print(f"Arduino returned error for '{command_to_send}': {line}")
                        return line  # Возвращаем сообщение об ошибке
                    else:
                        # Это может быть не ACK, а другой статус. Читаем его, но ждем ACK
                        print(f"Received intermediate data: {line}")

            print(f"Timeout waiting for ACK for '{command_to_send}'")
            return None  # Таймаут

        except serial.SerialException as e:
            print(f"Serial error during send/read: {e}")
            return None
        except Exception as e:
            print(f"Unexpected error during send/read: {e}")
            return None


# --- Состояние Устройства (для ответа приложению) ---
device_status = {
    "serverControlActive": False,
    "servo1": {"mode": "idle", "angle": 0},  # minAngle, если Arduino его шлет
    "servo2": {"mode": "idle", "angle": 0}
}

# ... (импорты, SERIAL_PORT, BAUD_RATE, TIMEOUT_SEC, lock, ser) ...

# --- Настройки ---
EXPECTED_ACK_PREFIX = "OK:"
STATUS_PREFIX = "STATUS:"
ERROR_PREFIX = "ERROR:"
TIMEOUT_SEC = 60

# Убираем "Arduino Initialized" из ожидаемых ACK, так как это стартовое сообщение.

# --- Функции connect_arduino, disconnect_arduino, send_arduino_command_with_ack ---
# Используем те же, что и в предыдущем рабочем варианте.
# Убедись, что send_arduino_command_with_ack собирает все строки ответа.

# --- Парсинг ответов от Arduino ---
def parse_arduino_response(response_text):
    """Парсит многострочный ответ от Arduino и обновляет device_status."""
    if not response_text:
        return

    lines = response_text.split('\n')

    for line in lines:
        line = line.strip()
        if not line: continue

        if line.startswith(EXPECTED_ACK_PREFIX):
            print(f"Received ACK: {line}")
            # Игнорируем ACK, если он не "Status sent."
            if "Status sent." in line:
                print("ACK confirmed status sent.")
            # Игнорируем "OK: Arduino Initialized" здесь, т.к. это стартовое сообщение
            if "Arduino Initialized" in line:
                print("Ignoring initial Arduino initialized message.")

        elif line.startswith(ERROR_PREFIX):
            print(f"Arduino reported error: {line}")
            device_status["error"] = line

        elif line.startswith(STATUS_PREFIX):
            parts = line.split(":")
            if len(parts) == 2:  # Ожидаем "STATUS:CurrentStatus"
                status_str = parts[1]
                if status_str == "Idle":
                    device_status["servo1"]["mode"] = "idle"
                    device_status["servo1"]["angle"] = 0
                    device_status["servo2"]["mode"] = "idle"
                    device_status["servo2"]["angle"] = 0
                elif status_str == "Running":  # Общий статус "Running"
                    # Можем обновить, если хотим, но лучше полагаться на статусы отдельных моторов
                    pass
            elif len(parts) == 4:  # Ожидаем "STATUS:CurrentStatus | Servo1:Mode:Angle | Servo2:Mode:Angle"
                # Пример: STATUS:Running | Servo1:MovingForward:120 | Servo2:Stopped:0

                # Парсим общий статус
                overall_status_part = parts[1]
                if "Running" in overall_status_part:
                    pass  # Общий статус Running
                elif "Idle" in overall_status_part:
                    device_status["servo1"]["mode"] = "idle"
                    device_status["servo1"]["angle"] = 0
                    device_status["servo2"]["mode"] = "idle"
                    device_status["servo2"]["angle"] = 0

                # Парсим статусы сервоприводов
                servo_parts = parts[2].split(" | ")  # Разделяем по " | "
                if len(servo_parts) == 2:  # Должно быть два серво

                    # Servo 1
                    s1_info = servo_parts[0].split(':')  # ["Servo1", "Stopped"] или ["Servo1", "MovingForward", "120"]
                    if len(s1_info) >= 2:
                        servo_name = s1_info[0]  # Servo1
                        mode_str = s1_info[1]
                        angle = 0
                        if len(s1_info) == 3:  # Если есть угол
                            try:
                                angle = int(s1_info[2])
                            except ValueError:
                                pass

                        if servo_name == "Servo1":
                            device_status["servo1"]["mode"] = get_mode_from_str(mode_str)
                            device_status["servo1"]["angle"] = angle

                    # Servo 2
                    s2_info = servo_parts[1].split(':')  # ["Servo2", "Stopped"] или ["Servo2", "MovingForward", "120"]
                    if len(s2_info) >= 2:
                        servo_name = s2_info[0]
                        mode_str = s2_info[1]
                        angle = 0
                        if len(s2_info) == 3:
                            try:
                                angle = int(s2_info[2])
                            except ValueError:
                                pass

                        if servo_name == "Servo2":
                            device_status["servo2"]["mode"] = get_mode_from_str(mode_str)
                            device_status["servo2"]["angle"] = angle

        else:
            # Это сообщение "OK: Arduino Initialized" или что-то похожее
            print(f"Received unsolicited line (likely initial): {line}")


# --- Вспомогательная функция для парсинга ---
def get_mode_from_str(mode_str):
    if "Stopped" in mode_str:
        return "idle"
    elif "MovingForward" in mode_str:
        return "moving_forward"
    elif "MovingBackward" in mode_str:
        return "moving_backward"
    return "unknown"


# --- Flask API Endpoints ---

@app.route('/device/status', methods=['GET'])
#@jwt_required()
def get_status():
    # Сначала отправляем команду GET_STATUS, чтобы получить актуальный статус
    arduino_response = None

    with lock:
        if ser and ser.is_open:
            try:
                ser.write(("GET_STATUS\n").encode('utf-8'))

                start_time = time.time()
                response_lines = []
                # Читаем, пока не истечет таймаут ИЛИ не получим ACK "OK: Status sent."
                while time.time() - start_time < TIMEOUT_SEC:
                    if ser.in_waiting > 0:
                        line = ser.readline().decode('utf-8').strip()
                        if line:
                            response_lines.append(line)
                            # Если получили ACK "OK: Status sent.", то это сигнал, что Arduino закончил
                            if line.startswith(EXPECTED_ACK_PREFIX) and "Status sent." in line:
                                time.sleep(0.1)  # Дочитаем остаток
                                while ser.in_waiting > 0:
                                    response_lines.append(ser.readline().decode('utf-8').strip())
                                break  # Получили ACK, выходим из цикла чтения

                arduino_response = "\n".join(response_lines).strip()

            except serial.SerialException as e:
                print(f"Serial error during GET_STATUS: {e}")
                arduino_response = None
            except Exception as e:
                print(f"Unexpected error during GET_STATUS: {e}")
                arduino_response = None

    if arduino_response:
        parse_arduino_response(arduino_response)  # Парсим все, что пришло
        return jsonify(device_status)
    else:
        print("Failed to fetch status from Arduino (timeout or no data).")
        device_status["error"] = "Could not fetch real-time status from Arduino"
        return jsonify(device_status), 503

    # Важно: тут нужно будет учесть, какой Arduino принадлежит этому пользователю
    #return jsonify(device_status)


#def control_device():
    #current_user = get_jwt_identity() # Получаем имя пользователя из токена
    # ... (код обработки команды, как раньше) ...

@app.route('/device/control', methods=['POST'])
#@jwt_required() # Эта декорация проверяет токен
def control_device():
    data = request.get_json()
    app_command = data.get('command')
    #current_user = get_jwt_identity()  # Получаем имя пользователя из токена

    arduino_command = ""

    if app_command == "action_1_start":
        arduino_command = "ACTION_1_START"
    elif app_command == "action_1_stop":
        arduino_command = "ACTION_1_STOP"
    elif app_command == "action_2_start":
        arduino_command = "ACTION_2_START"
    elif app_command == "action_2_stop":
        arduino_command = "ACTION_2_STOP"
    elif app_command == "stop_all":
        arduino_command = "STOP_ALL"
    else:
        return jsonify({"error": f"Unknown app command: {app_command}"}), 400

    if arduino_command:
        response = send_arduino_command_with_ack(arduino_command)

        if response is not None:
            parse_arduino_response(response)  # Парсим ответ, который пришел после команды
            return jsonify(
                {"message": f"Command '{app_command}' sent and processed.", "arduino_response": response}), 200
        else:
            return jsonify({"error": "Failed to get ACK/response from Arduino or Arduino timed out."}), 500
    else:
        return jsonify({"error": "No Arduino command generated for app command"}), 400

    # Здесь нужно будет учесть, к какому устройству относится текущий пользователь
    #return jsonify({"message": f"Command processed for user {current_user}"}), 200

# --- __main__ блок ---
if __name__ == '__main__':
    DEBUG_MODE = False

    if connect_arduino():
        try:
            print(f"Starting Flask server on port 5000 with debug={DEBUG_MODE}")
            app.run(host='192.168.3.12', port=5000, debug=DEBUG_MODE)
        finally:
            disconnect_arduino()
    else:
        print("Failed to start Flask server due to Arduino connection error.")
        sys.exit(1)
