package dev.abacaxi.logistics.contracts.customs.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class CustomsEventReceiverGrpc {

  private CustomsEventReceiverGrpc() {}

  public static final java.lang.String SERVICE_NAME = "logistics.customs.v1.CustomsEventReceiver";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent,
      dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement> getPublishCustomsEventMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "PublishCustomsEvent",
      requestType = dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent.class,
      responseType = dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent,
      dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement> getPublishCustomsEventMethod() {
    io.grpc.MethodDescriptor<dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent, dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement> getPublishCustomsEventMethod;
    if ((getPublishCustomsEventMethod = CustomsEventReceiverGrpc.getPublishCustomsEventMethod) == null) {
      synchronized (CustomsEventReceiverGrpc.class) {
        if ((getPublishCustomsEventMethod = CustomsEventReceiverGrpc.getPublishCustomsEventMethod) == null) {
          CustomsEventReceiverGrpc.getPublishCustomsEventMethod = getPublishCustomsEventMethod =
              io.grpc.MethodDescriptor.<dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent, dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "PublishCustomsEvent"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement.getDefaultInstance()))
              .setSchemaDescriptor(new CustomsEventReceiverMethodDescriptorSupplier("PublishCustomsEvent"))
              .build();
        }
      }
    }
    return getPublishCustomsEventMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static CustomsEventReceiverStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CustomsEventReceiverStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CustomsEventReceiverStub>() {
        @java.lang.Override
        public CustomsEventReceiverStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CustomsEventReceiverStub(channel, callOptions);
        }
      };
    return CustomsEventReceiverStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports all types of calls on the service
   */
  public static CustomsEventReceiverBlockingV2Stub newBlockingV2Stub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CustomsEventReceiverBlockingV2Stub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CustomsEventReceiverBlockingV2Stub>() {
        @java.lang.Override
        public CustomsEventReceiverBlockingV2Stub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CustomsEventReceiverBlockingV2Stub(channel, callOptions);
        }
      };
    return CustomsEventReceiverBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static CustomsEventReceiverBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CustomsEventReceiverBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CustomsEventReceiverBlockingStub>() {
        @java.lang.Override
        public CustomsEventReceiverBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CustomsEventReceiverBlockingStub(channel, callOptions);
        }
      };
    return CustomsEventReceiverBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static CustomsEventReceiverFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CustomsEventReceiverFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CustomsEventReceiverFutureStub>() {
        @java.lang.Override
        public CustomsEventReceiverFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CustomsEventReceiverFutureStub(channel, callOptions);
        }
      };
    return CustomsEventReceiverFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void publishCustomsEvent(dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent request,
        io.grpc.stub.StreamObserver<dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getPublishCustomsEventMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service CustomsEventReceiver.
   */
  public static abstract class CustomsEventReceiverImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return CustomsEventReceiverGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service CustomsEventReceiver.
   */
  public static final class CustomsEventReceiverStub
      extends io.grpc.stub.AbstractAsyncStub<CustomsEventReceiverStub> {
    private CustomsEventReceiverStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CustomsEventReceiverStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CustomsEventReceiverStub(channel, callOptions);
    }

    /**
     */
    public void publishCustomsEvent(dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent request,
        io.grpc.stub.StreamObserver<dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getPublishCustomsEventMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service CustomsEventReceiver.
   */
  public static final class CustomsEventReceiverBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<CustomsEventReceiverBlockingV2Stub> {
    private CustomsEventReceiverBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CustomsEventReceiverBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CustomsEventReceiverBlockingV2Stub(channel, callOptions);
    }

    /**
     */
    public dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement publishCustomsEvent(dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getPublishCustomsEventMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service CustomsEventReceiver.
   */
  public static final class CustomsEventReceiverBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<CustomsEventReceiverBlockingStub> {
    private CustomsEventReceiverBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CustomsEventReceiverBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CustomsEventReceiverBlockingStub(channel, callOptions);
    }

    /**
     */
    public dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement publishCustomsEvent(dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getPublishCustomsEventMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service CustomsEventReceiver.
   */
  public static final class CustomsEventReceiverFutureStub
      extends io.grpc.stub.AbstractFutureStub<CustomsEventReceiverFutureStub> {
    private CustomsEventReceiverFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CustomsEventReceiverFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CustomsEventReceiverFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement> publishCustomsEvent(
        dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getPublishCustomsEventMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_PUBLISH_CUSTOMS_EVENT = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_PUBLISH_CUSTOMS_EVENT:
          serviceImpl.publishCustomsEvent((dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent) request,
              (io.grpc.stub.StreamObserver<dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getPublishCustomsEventMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              dev.abacaxi.logistics.contracts.customs.v1.CustomsEvent,
              dev.abacaxi.logistics.contracts.customs.v1.CustomsEventAcknowledgement>(
                service, METHODID_PUBLISH_CUSTOMS_EVENT)))
        .build();
  }

  private static abstract class CustomsEventReceiverBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    CustomsEventReceiverBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return dev.abacaxi.logistics.contracts.customs.v1.CustomsEventsProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("CustomsEventReceiver");
    }
  }

  private static final class CustomsEventReceiverFileDescriptorSupplier
      extends CustomsEventReceiverBaseDescriptorSupplier {
    CustomsEventReceiverFileDescriptorSupplier() {}
  }

  private static final class CustomsEventReceiverMethodDescriptorSupplier
      extends CustomsEventReceiverBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    CustomsEventReceiverMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (CustomsEventReceiverGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new CustomsEventReceiverFileDescriptorSupplier())
              .addMethod(getPublishCustomsEventMethod())
              .build();
        }
      }
    }
    return result;
  }
}
