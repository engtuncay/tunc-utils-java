package ozpasyazilim.utils.core;

import ozpasyazilim.utils.fiContainers.Fdr;

@FunctionalInterface
public interface RunnableFdr {

    public abstract void run(Fdr fdr);

}