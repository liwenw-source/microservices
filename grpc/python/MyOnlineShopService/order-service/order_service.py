import grpc
from concurrent import futures
import order_pb2
import order_pb2_grpc
import user_pb2
import user_pb2_grpc

class OrderService(order_pb2_grpc.OrderServiceServicer):
    def __init__(self):
        self.orders = {}
        self.order_counter = 0

    def CreateOrder(self, request, context):
        # Call User Service to verify user exists
        try:
            with grpc.insecure_channel('user-service:50051') as channel:
                stub = user_pb2_grpc.UserServiceStub(channel)
                user_response = stub.GetUser(user_pb2.UserRequest(user_id=request.user_id))
                
                if not user_response.id:
                    context.set_code(grpc.StatusCode.NOT_FOUND)
                    context.set_details("User not found")
                    return order_pb2.OrderResponse()
        except grpc.RpcError as e:
            context.set_code(grpc.StatusCode.INTERNAL)
            context.set_details(f"Failed to verify user: {str(e)}")
            return order_pb2.OrderResponse()

        # Create order
        self.order_counter += 1
        order_id = self.order_counter
        self.orders[order_id] = {
            "id": order_id,
            "user_id": request.user_id,
            "product": request.product,
            "quantity": request.quantity
        }

        return order_pb2.OrderResponse(
            id=order_id,
            user_id=request.user_id,
            product=request.product,
            quantity=request.quantity,
            status="CREATED"
        )

    def GetOrder(self, request, context):
        order = self.orders.get(request.order_id)
        if order:
            return order_pb2.OrderResponse(
                id=order["id"],
                user_id=order["user_id"],
                product=order["product"],
                quantity=order["quantity"],
                status="CREATED"
            )
        else:
            context.set_code(grpc.StatusCode.NOT_FOUND)
            context.set_details("Order not found")
            return order_pb2.OrderResponse()

def serve():
    server = grpc.server(futures.ThreadPoolExecutor(max_workers=10))
    order_pb2_grpc.add_OrderServiceServicer_to_server(OrderService(), server)
    server.add_insecure_port('[::]:50052')
    print("Order Service started on port 50052")
    server.start()
    server.wait_for_termination()

if __name__ == '__main__':
    serve()