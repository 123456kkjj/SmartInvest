
export default {
    /**
     * Adds class to element.
     * @param {string} className
     */
    addClass: function (el: HTMLElement, className: string) {
        if (el instanceof HTMLElement)
            if (el.classList) {
                el.classList.add(className);
            } else {
                el.className += " " + className;
            }
    },

    /**
     * Removes class from element.
     * @param {string} className
     */
    removeClass: function (el: HTMLElement, className: string) {
        if (el instanceof HTMLElement) {
            if (el.classList) {
                el.classList.remove(className);
            } else {
                el.className = el.className.replace(
                    new RegExp("(^|\\b)" + className + "(\\b|$)", "gi"),
                    " "
                );
            }
        }
    },

    /**
     * Prepends child nodes to base element.
     * @param {Node[]} nodesToPrepend
     */
    prepend: function (el: HTMLElement, nodesToPrepend: any) {
        const nodes = Array.prototype.slice.call(nodesToPrepend);
        let i = nodes.length;

        if (el)
            while (i--) {
                el.insertBefore(nodes[i], el.firstChild);
            }
    },

    /**
     * Appends child nodes to base element.
     * @param {Node[]} nodesToAppend
     */
    append: function (el: HTMLElement, nodesToAppend: any) {
        if (el) {
            const nodes = Array.prototype.slice.call(nodesToAppend);

            for (let i = 0, len = nodes.length; i < len; ++i) {
                el.appendChild(nodes[i]);
            }
        }
    },

    /**
     * Removes base element from DOM.
     */
    remove: function (el: HTMLElement) {
        if (el && el.parentNode) {
            el.parentNode.removeChild(el);
            el = null;
        }
    },
}