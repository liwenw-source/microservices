import grpc
from concurrent import futures
import time
import user_pb2
import user_pb2_grpc

class UserService(user_pb2_grpc.UserServiceServicer):
    def __init__(self):
        self.users = {
            1: {"id": 1, "name": "Alice", "email": "alice@example.com"},
            2: {"id": 2, "name": "Bob", "email": "bob@example.com"},
        }

    def GetUser(self, request, context):
        user = self.users.get(request.user_id)
        if user:
            return user_pb2.UserResponse(
                id=user["id"],
                name=user["name"],
                email=user["email"]
            )
        else:
            context.set_code(grpc.StatusCode.NOT_FOUND)
            context.set_details("User not found")
            return user_pb2.UserResponse()

    def CreateUser(self, request, context):
        user_id = max(self.users.keys()) + 1 if self.users else 1
        self.users[user_id] = {
            "id": user_id,
            "name": request.name,
            "email": request.email
        }
        return user_pb2.UserResponse(
            id=user_id,
            name=request.name,
            email=request.email
        )

def serve():
    server = grpc.server(futures.ThreadPoolExecutor(max_workers=10))
    user_pb2_grpc.add_UserServiceServicer_to_server(UserService(), server)
    server.add_insecure_port('[::]:50051')
    print("User Service started on port 50051")
    server.start()
    server.wait_for_termination()

if __name__ == '__main__':
    serve()
    