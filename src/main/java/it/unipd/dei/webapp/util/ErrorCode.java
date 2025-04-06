package it.unipd.dei.webapp.util;

import it.unipd.dei.webapp.resource.entities.Message;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.OutputStream;

public enum ErrorCode {
    UNEXPECTED_REGISTRATION_ERROR("Unexpected error while performing the user registration",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Unexpected error while performing the user registration",
            "EA428",
            "Contact the administrator"),
    UNEXPECTED_REPLAY_ERROR("Unexpected error while performing the replay of the match",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Unexpected error while performing the replay of the match",
            "EA537",
            "Contact the administrator"),
    UNEXPECTED_RESET_ERROR("Unexpected error while performing the reset of the match",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Unexpected error while performing the reset of the game",
            "EA264",
            "Contact the administrator"),
    UNEXPECTED_START_MATCH_ERROR("Unexpected error while starting a new match",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Unexpected error while starting a new match",
            "EA855",
            "Contact the administrator"),
    UNEXPECTED_UNDO_ERROR("Unexpected error while undoing a move of the match",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Unexpected error while undoing a move of the match",
            "EA392",
            "Contact the administrator"),
    UNEXPECTED_BOARD_RETRIEVAL_ERROR("Unexpected error while retrieving the match board",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Unexpected error while retrieving the match board",
            "EA911",
            "Contact the administrator"),
    UNEXPECTED_LOGIN_ERROR("Unexpected error while performing the user login",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Unexpected error while performing the user login",
            "EA476",
            "Contact the administrator"),
    UNEXPECTED_ERROR("Unexpected error while performing request actions",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Internal server error",
            "EA139",
            "Internal server error please contact the administrator"),
    INVALID_IO_OPERATION("Invalid IO operation access operation",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Internal server error",
            "EA882",
            "Internal server error please contact the administrator"),
    INVALID_DATABASE_OPERATION("Invalid database access operation",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "Internal server error",
            "EA244",
            "Internal server error please contact the administrator"),
    WRONG_FORMAT("Invalid request format",
            HttpServletResponse.SC_BAD_REQUEST,
            "Invalid request format"),
    PASSWORD_MISSING("Password missing",
            HttpServletResponse.SC_BAD_REQUEST,
            "Password missing"),
    WRONG_CREDENTIALS("Submitted invalid credentials",
            HttpServletResponse.SC_BAD_REQUEST,
            "Submitted credentials are wrong"),
    USER_NOT_FOUND("User not found",
            HttpServletResponse.SC_BAD_REQUEST,
            "User not found"),
    INVALID_MOVEMENT("Invalid tile movement",
            HttpServletResponse.SC_BAD_REQUEST,
            "Invalid movement"),
    RESOURCE_NOT_FOUND("Resource not found",
            HttpServletResponse.SC_NOT_FOUND,
            "Resource not found");


    private final Message message;
    private final String logError;
    private final int httpCode;

    ErrorCode(String logError, int httpCode, String message, String errorCode, String errorDetails) {
        this.logError = logError;
        this.httpCode = httpCode;
        this.message = new Message(message, errorCode, errorDetails);
    }

    ErrorCode(String logError, int httpCode, String message) {
        this.logError = logError;
        this.httpCode = httpCode;
        this.message = new Message(message);
    }

    public void sendError(Logger logger, HttpServletResponse res) throws IOException {
        logger.error(logError);
        try (OutputStream out  = res.getOutputStream()) {
            message.toJSON(out);
            res.setStatus(httpCode);
        }
    }

    public void sendError(Logger logger, HttpServletResponse res, Throwable throwable) throws IOException {
        logger.error(logError, throwable);
        try (OutputStream out  = res.getOutputStream()) {
            message.toJSON(out);
            res.setStatus(httpCode);
        }
    }

    public void sendInfo(Logger logger, HttpServletResponse res) throws IOException {
        logger.info(logError);
        try (OutputStream out  = res.getOutputStream()) {
            message.toJSON(out);
            res.setStatus(httpCode);
        }
    }

    public void sendWarn(Logger logger, HttpServletResponse res) throws IOException {
        logger.warn(logError);
        try (OutputStream out  = res.getOutputStream()) {
            message.toJSON(out);
            res.setStatus(httpCode);
        }
    }

    public void sendWarn(Logger logger, HttpServletResponse res, Throwable throwable) throws IOException {
        logger.warn(logError, throwable);
        try (OutputStream out  = res.getOutputStream()) {
            message.toJSON(out);
            res.setStatus(httpCode);
        }
    }
}