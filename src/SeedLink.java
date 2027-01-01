package seedlens;

import kaptainwutax.seedcrackerX.api.SeedCrackerAPI;

public final class SeedLink implements SeedCrackerAPI {
 @Override public void pushWorldSeed(long value) {
  Incoming.offer(value);
 }
}
