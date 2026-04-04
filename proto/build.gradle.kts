plugins {
    kotlin("jvm")
    alias(libs.plugins.googleProtobuf)
}

group = "dev.rodrigotx.iris"
version = "unspecified"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))

    // gRPC and protobuf
    implementation(libs.grpcKotlinStub)
    implementation(libs.grpcProtobuf)
    implementation(libs.grpcStub)
    implementation(libs.protobufJava)

    // Coroutines (required for gRPC Kotlin Flow support)
    implementation(libs.kotlinxCoroutines)

    // Logging
    implementation(libs.kotlinLogging)
    implementation(libs.slf4jSimple)

    testImplementation(kotlin("test"))
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:${libs.versions.protobuf.get()}"
    }
    plugins {
        create("grpc") {
            artifact = "io.grpc:protoc-gen-grpc-java:${libs.versions.grpc.get()}"
        }
        create("grpckt") {
            artifact = "io.grpc:protoc-gen-grpc-kotlin:${libs.versions.grpcKotlin.get()}:jdk8@jar"
        }
    }
    generateProtoTasks {
        all().forEach { task ->
            task.plugins {
                create("grpc")
                create("grpckt")
            }
        }
    }
}

