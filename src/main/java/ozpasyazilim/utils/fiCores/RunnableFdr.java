package ozpasyazilim.utils.fiCores;

import ozpasyazilim.utils.fiContainers.Fdr;

@FunctionalInterface
public interface RunnableFdr {

    public abstract void run(Fdr fdr);

}