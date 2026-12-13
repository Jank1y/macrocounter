package si.fri.macrocounter.data;

/** Rezultat asinhrone operacije repozitorija. Klici pridejo na glavni nit. */
public interface Callback<T> {
    void onSuccess(T value);

    void onError(AppError error);
}
