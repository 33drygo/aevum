package dev.drygo.aevum.mark;

// A named checkpoint recorded on a timer/stopwatch instance.
//   seconds     -> elapsed (stopwatch) or remaining (timer) at the moment it was marked
//   epochMillis -> wall-clock time it was marked
public record Mark(long seconds, long epochMillis) {}
