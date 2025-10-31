public enum Difficulty {
    EASY(200), MEDIUM(150), HARD(100);
    
    private final int delay;
    
    Difficulty(int delay) {
        this.delay = delay;
    }
    
    public int getDelay() {
        return delay;
    }
}