package arcaneresearch.common.tiles.crafting;

import java.util.List;
import java.util.function.IntFunction;






public final class RecipeCatalogResolver {

    private RecipeCatalogResolver() {
    }











    public static <T> boolean resolve(List<Integer> hashes, List<T> storedAspects,
                                      List<String> owners, IntFunction<T> lookup, T empty) {
        while (storedAspects.size() > hashes.size()) {
            storedAspects.remove(storedAspects.size() - 1);
        }
        while (owners.size() > hashes.size()) {
            owners.remove(owners.size() - 1);
        }

        boolean allResolved = true;
        for (int i = 0; i < hashes.size(); i++) {
            while (owners.size() <= i) {
                owners.add("");
            }
            T aspects = lookup.apply(hashes.get(i));
            if (aspects == null) {
                allResolved = false;
                if (storedAspects.size() <= i) {
                    storedAspects.add(empty);
                }
                continue;
            }
            if (storedAspects.size() <= i) {
                storedAspects.add(aspects);
            } else {
                storedAspects.set(i, aspects);
            }
        }
        return allResolved;
    }






    public static boolean sameHashes(List<Integer> current, List<Integer> previous) {
        return current.equals(previous);
    }
}
