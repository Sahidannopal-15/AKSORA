export function EmptyState({ title, description, action, icon: Icon }) {
  return (
    <div className="py-10 text-center">
      {Icon && (
        <Icon className="mx-auto h-8 w-8 text-grafit-pudar" aria-hidden="true" />
      )}
      <h2 className="mt-3 font-judul text-xl text-grafit">{title}</h2>
      {description && (
        <p className="mx-auto mt-1 max-w-md text-sm text-grafit-pudar">{description}</p>
      )}
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}