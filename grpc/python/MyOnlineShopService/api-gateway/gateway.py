from flask import Flask, request, jsonify
import grpc
import user_pb2
import user_pb2_grpc
import order_pb2
import order_pb2_grpc

app = Flask(__name__)

@app.route('/users/<int:user_id>', methods=['GET'])
def get_user(user_id):
    try:
        with grpc.insecure_channel('user-service:50051') as channel:
            stub = user_pb2_grpc.UserServiceStub(channel)
            response = stub.GetUser(user_pb2.UserRequest(user_id=user_id))
            return jsonify({
                "id": response.id,
                "name": response.name,
                "email": response.email
            })
    except grpc.RpcError as e:
        return jsonify({"error": str(e.details())}), 404

@app.route('/users', methods=['POST'])
def create_user():
    data = request.json
    try:
        with grpc.insecure_channel('user-service:50051') as channel:
            stub = user_pb2_grpc.UserServiceStub(channel)
            response = stub.CreateUser(user_pb2.CreateUserRequest(
                name=data['name'],
                email=data['email']
            ))
            return jsonify({
                "id": response.id,
                "name": response.name,
                "email": response.email
            }), 201
    except grpc.RpcError as e:
        return jsonify({"error": str(e.details())}), 500

@app.route('/orders', methods=['POST'])
def create_order():
    data = request.json
    try:
        with grpc.insecure_channel('order-service:50052') as channel:
            stub = order_pb2_grpc.OrderServiceStub(channel)
            response = stub.CreateOrder(order_pb2.CreateOrderRequest(
                user_id=data['user_id'],
                product=data['product'],
                quantity=data['quantity']
            ))
            return jsonify({
                "id": response.id,
                "user_id": response.user_id,
                "product": response.product,
                "quantity": response.quantity,
                "status": response.status
            }), 201
    except grpc.RpcError as e:
        return jsonify({"error": str(e.details())}), 500

@app.route('/orders/<int:order_id>', methods=['GET'])
def get_order(order_id):
    try:
        with grpc.insecure_channel('order-service:50052') as channel:
            stub = order_pb2_grpc.OrderServiceStub(channel)
            response = stub.GetOrder(order_pb2.OrderRequest(order_id=order_id))
            return jsonify({
                "id": response.id,
                "user_id": response.user_id,
                "product": response.product,
                "quantity": response.quantity,
                "status": response.status
            })
    except grpc.RpcError as e:
        return jsonify({"error": str(e.details())}), 404

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=8000)