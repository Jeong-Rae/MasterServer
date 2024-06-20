package org.codequistify.master.vw.application.terminal;

public class TerminalCreationInProgressException extends RuntimeException {
    public TerminalCreationInProgressException() {
        super("이미 터미널을 생성 중입니다.");
    }
}
