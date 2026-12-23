package electrodynamics.datagen.server.tags;

import java.util.function.Function;

import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/**
 * In 26.2 tag datagen adds entries as ResourceKeys rather than runtime values.
 * This appender delegates everything to the wrapped TagAppender while
 * additionally accepting raw values, resolved through the given resolver
 * function, so existing value-based add() call sites can be kept as-is.
 */
public class ValueTagAppender<T> implements TagAppender<T> {

    private final TagAppender<T> inner;
    private final Function<T, ResourceKey<T>> keyResolver;

    public ValueTagAppender(TagAppender<T> inner, Function<T, ResourceKey<T>> keyResolver) {
	this.inner = inner;
	this.keyResolver = keyResolver;
    }

    public ValueTagAppender<T> add(T value) {
	inner.add(keyResolver.apply(value));
	return this;
    }

    @SafeVarargs
    public final ValueTagAppender<T> add(T... values) {
	for (T value : values) {
	    add(value);
	}
	return this;
    }

    @Override
    public TagAppender<T> add(ResourceKey<T> element) {
	inner.add(element);
	return this;
    }

    @Override
    public TagAppender<T> addOptional(ResourceKey<T> element) {
	inner.addOptional(element);
	return this;
    }

    @Override
    public TagAppender<T> addTag(TagKey<T> tag) {
	inner.addTag(tag);
	return this;
    }

    @Override
    public TagAppender<T> addOptionalTag(TagKey<T> tag) {
	inner.addOptionalTag(tag);
	return this;
    }

    @Override
    public TagAppender<T> add(net.minecraft.tags.TagEntry entry) {
	inner.add(entry);
	return this;
    }

    @Override
    public TagAppender<T> replace(boolean value) {
	inner.replace(value);
	return this;
    }

    @Override
    public TagAppender<T> remove(TagKey<T> tag) {
	inner.remove(tag);
	return this;
    }

    @Override
    public TagAppender<T> remove(ResourceKey<T> element) {
	inner.remove(element);
	return this;
    }
}