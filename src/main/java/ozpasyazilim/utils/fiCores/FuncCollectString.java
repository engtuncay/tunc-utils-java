package ozpasyazilim.utils.fiCores;

/**
 * bunun yerine function<T,String> kullanalabilir
 *
 * @param <E>
 */
@Deprecated
@FunctionalInterface
public interface FuncCollectString<E> {

	public String getValue(E e);
}
