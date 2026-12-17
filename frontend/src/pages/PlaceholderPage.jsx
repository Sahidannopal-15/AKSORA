import { Skeleton } from "../components/ui/Skeleton.jsx";

export function PlaceholderPage({ title, description }) {
  return (
    <section className="mx-auto max-w-3xl">
      <h1 className="font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">
        {title}
      </h1>
      <p className="mt-3 max-w-prose text-base text-grafit-pudar">{description}</p>
      <div className="mt-8">
        <Skeleton className="h-40 w-full rounded-kontrol" label="Kerangka halaman" />
      </div>
    </section>
  );
}