package it.unipd.dei.webapp.util;

import it.unipd.dei.webapp.resource.entities.Message;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.OutputStream;

public class ResponseUtil {
    private static final String JSON_UTF_8_MEDIA_TYPE = "application/json; charset=utf-8";

    public static void sendBadRequest(
            String message,
            String errorCode,
            String errorDetails,
            Logger logger,
            HttpServletResponse response) {
        try (OutputStream outputStream = response.getOutputStream()) {
            logger.warn(message);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType(JSON_UTF_8_MEDIA_TYPE);
            new Message(message, errorCode, errorDetails).toJSON(outputStream);
        } catch (IOException e) {
            logger.error("Unable to send bad response error", e);
        }
    }

    public static void sendResourceNotFound(
            String message,
            String errorCode,
            String errorDetails,
            Logger logger,
            HttpServletResponse response) {
        try (OutputStream outputStream = response.getOutputStream()) {
            logger.warn(message);
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.setContentType(JSON_UTF_8_MEDIA_TYPE);
            new Message(message, errorCode, errorDetails).toJSON(outputStream);
        } catch (IOException e) {
            logger.error("Unable to send bad response error", e);
        }
    }

    public static void sendUnauthorized(String message, Logger logger, HttpServletResponse response) {
        try (OutputStream outputStream = response.getOutputStream()) {
            logger.info(message);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(JSON_UTF_8_MEDIA_TYPE);
            new Message(message).toJSON(outputStream);
        } catch (IOException e) {
            logger.error("Unable to send success response error", e);
        }
    }

    public static void sendSuccess(String message, Logger logger, HttpServletResponse response) {
        try (OutputStream outputStream = response.getOutputStream()) {
            logger.info(message);
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType(JSON_UTF_8_MEDIA_TYPE);
            new Message(message).toJSON(outputStream);
        } catch (IOException e) {
            logger.error("Unable to send success response error", e);
        }
    }

    public static void sendInternalServerError(
            String message,
            String errorCode,
            String errorDetails,
            Throwable t,
            Logger logger,
            HttpServletResponse response) {
        try (OutputStream outputStream = response.getOutputStream()) {
            logger.error("Internal Server Error: " + message, t);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType(JSON_UTF_8_MEDIA_TYPE);
            new Message(message, errorCode, errorDetails).toJSON(outputStream);
        } catch (IOException e) {
            logger.error("Unable to send success response error", e);
        }
    }

    public static void sendMethodNotAllowed(
            String message,
            String errorCode,
            String errorDetails,
            Logger logger,
            HttpServletResponse response) {
        try (OutputStream outputStream = response.getOutputStream()) {
            logger.info(message);
            response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            response.setContentType(JSON_UTF_8_MEDIA_TYPE);
            new Message(message, errorCode, errorDetails).toJSON(outputStream);
        } catch (IOException e) {
            logger.error("Unable to send success response error", e);
        }
    }

    public static void sendConflict(
            String message,
            String errorCode,
            String errorDetails,
            Logger logger,
            HttpServletResponse response) {
        try (OutputStream outputStream = response.getOutputStream()) {
            logger.info(message);
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            response.setContentType(JSON_UTF_8_MEDIA_TYPE);
            new Message(message, errorCode, errorDetails).toJSON(outputStream);
        } catch (IOException e) {
            logger.error("Unable to send success response error", e);
        }
    }
}
