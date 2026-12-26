package com.nexora.exception;

public final class BusinessExceptions {

  private BusinessExceptions() {}

  public static class NotFound extends RuntimeException {

    public NotFound(String m) {
      super(m);
    }
  }

  public static class Conflict extends RuntimeException {

    public Conflict(String m) {
      super(m);
    }
  }

  public static class InsufficientStock extends RuntimeException {

    public InsufficientStock(String m) {
      super(m);
    }
  }

  public static class Forbidden extends RuntimeException {

    public Forbidden(String m) {
      super(m);
    }
  }
}
