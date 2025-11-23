package org.example.app

sealed class Operation {
    class Read(val key: String) : Operation()
    class Write(val key: String, val value: String) : Operation()
}