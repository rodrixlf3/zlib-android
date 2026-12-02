package com.rodrixlf3.zlibandroid.data.remote

sealed class EapiException(message: String) : Exception(message)

class SessionExpiredException : EapiException("session expired, login again")

class BotProtectionException(val statusCode: Int) : EapiException("bot protection page (HTTP $statusCode)")

class LoginFailedException(message: String) : EapiException(message)

class HttpException(val statusCode: Int) : EapiException("HTTP $statusCode")

class ApiException(message: String) : EapiException(message)
