/* ============================================================
   XML Pipeline Architecture Dashboard — Interactivity
   ============================================================ */

document.addEventListener('DOMContentLoaded', () => {
    initNavigation();
    initCounters();
    initScrollAnimations();
    initCodeExpanders();
    initApiTabs();
    initFlowSteps();
    initPipelineAnimation();
    initCapacityBars();
});

/* ---- Navigation ---- */
function initNavigation() {
    const nav = document.getElementById('nav');
    const links = document.querySelectorAll('.nav__link');
    const sections = document.querySelectorAll('.section');

    // Scroll-based nav styling
    window.addEventListener('scroll', () => {
        nav.classList.toggle('scrolled', window.scrollY > 50);

        // Active section detection
        let current = '';
        sections.forEach(section => {
            const rect = section.getBoundingClientRect();
            if (rect.top <= 150 && rect.bottom > 150) {
                current = section.id;
            }
        });

        links.forEach(link => {
            link.classList.remove('active');
            if (link.getAttribute('data-section') === current) {
                link.classList.add('active');
            }
        });
    });

    // Smooth scroll on click
    links.forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            const target = document.getElementById(link.getAttribute('data-section'));
            if (target) {
                target.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }
        });
    });
}

/* ---- Animated Counters ---- */
function initCounters() {
    const counters = document.querySelectorAll('[data-counter]');
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                animateCounter(entry.target);
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.5 });

    counters.forEach(el => observer.observe(el));
}

function animateCounter(el) {
    const target = parseFloat(el.getAttribute('data-counter'));
    const prefix = el.getAttribute('data-prefix') || '';
    const suffix = el.getAttribute('data-suffix') || '';
    const isFloat = target % 1 !== 0;
    const duration = 2000;
    const startTime = performance.now();

    function update(currentTime) {
        const elapsed = currentTime - startTime;
        const progress = Math.min(elapsed / duration, 1);
        // Ease out cubic
        const eased = 1 - Math.pow(1 - progress, 3);
        const current = eased * target;

        if (isFloat) {
            el.textContent = prefix + current.toFixed(1) + suffix;
        } else {
            el.textContent = prefix + Math.floor(current).toLocaleString() + suffix;
        }

        if (progress < 1) {
            requestAnimationFrame(update);
        }
    }

    requestAnimationFrame(update);
}

/* ---- Scroll Animations ---- */
function initScrollAnimations() {
    // Add animate-on-scroll class to key elements
    const targets = document.querySelectorAll(
        '.service-card, .db-card, .capacity-card, .workflow-card, .tool-card, ' +
        '.api-endpoint, .pipeline-stage, .flow-node'
    );

    targets.forEach((el, i) => {
        el.classList.add('animate-on-scroll');
        el.style.transitionDelay = `${(i % 6) * 0.08}s`;
    });

    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('visible');
            }
        });
    }, { threshold: 0.1, rootMargin: '0px 0px -50px 0px' });

    document.querySelectorAll('.animate-on-scroll').forEach(el => observer.observe(el));
}

/* ---- Code Expanders ---- */
function initCodeExpanders() {
    document.querySelectorAll('.btn-expand').forEach(btn => {
        btn.addEventListener('click', () => {
            const targetId = btn.getAttribute('data-target');
            const codeBlock = document.getElementById(targetId);
            if (!codeBlock) return;

            const isExpanded = codeBlock.classList.toggle('expanded');
            btn.textContent = isExpanded ? 'Hide Code' : 'View Core Logic';
        });
    });
}

/* ---- API Tabs ---- */
function initApiTabs() {
    const tabs = document.querySelectorAll('.api-tab');
    const panels = document.querySelectorAll('.api-panel');

    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            const targetApi = tab.getAttribute('data-api');

            tabs.forEach(t => t.classList.remove('active'));
            panels.forEach(p => p.classList.remove('active'));

            tab.classList.add('active');
            const panel = document.getElementById(`api-${targetApi}`);
            if (panel) panel.classList.add('active');
        });
    });
}

/* ---- Flow Steps ---- */
function initFlowSteps() {
    const steps = document.querySelectorAll('.flow-step');
    const nodes = document.querySelectorAll('.flow-node[data-step]');

    steps.forEach(step => {
        step.addEventListener('click', () => {
            const stepNum = step.getAttribute('data-step');

            steps.forEach(s => s.classList.remove('active'));
            step.classList.add('active');

            nodes.forEach(node => {
                node.classList.remove('flow-node--active');
                if (node.getAttribute('data-step') === stepNum) {
                    node.classList.add('flow-node--active');
                }
            });
        });

        step.addEventListener('mouseenter', () => {
            const stepNum = step.getAttribute('data-step');
            nodes.forEach(node => {
                if (node.getAttribute('data-step') === stepNum) {
                    node.classList.add('flow-node--active');
                }
            });
        });

        step.addEventListener('mouseleave', () => {
            const activeStep = document.querySelector('.flow-step.active');
            const activeNum = activeStep ? activeStep.getAttribute('data-step') : null;
            nodes.forEach(node => {
                if (node.getAttribute('data-step') !== activeNum) {
                    node.classList.remove('flow-node--active');
                }
            });
        });
    });

    // Auto-cycle through steps
    let currentStep = 0;
    setInterval(() => {
        if (document.hidden) return;
        const archSection = document.getElementById('architecture');
        const rect = archSection.getBoundingClientRect();
        if (rect.top > window.innerHeight || rect.bottom < 0) return;

        currentStep = (currentStep % 7) + 1;
        const step = document.querySelector(`.flow-step[data-step="${currentStep}"]`);
        if (step) step.click();
    }, 3000);
}

/* ---- Pipeline Animation ---- */
function initPipelineAnimation() {
    const stages = document.querySelectorAll('.pipeline-stage');
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                animatePipeline(stages);
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.3 });

    const pipeline = document.querySelector('.pipeline');
    if (pipeline) observer.observe(pipeline);
}

function animatePipeline(stages) {
    stages.forEach((stage, i) => {
        setTimeout(() => {
            stage.classList.add('animated');
        }, i * 300);
    });
}

/* ---- Capacity Bars ---- */
function initCapacityBars() {
    const bars = document.querySelectorAll('.capacity-bar__fill');
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const bar = entry.target;
                const width = bar.getAttribute('data-width');
                bar.style.setProperty('--target-width', width);
                bar.classList.add('animated');
                observer.unobserve(bar);
            }
        });
    }, { threshold: 0.5 });

    bars.forEach(bar => observer.observe(bar));
}

/* ---- Particle effect on hero (subtle) ---- */
(function initParticles() {
    const hero = document.querySelector('.section--hero');
    if (!hero) return;

    for (let i = 0; i < 20; i++) {
        const particle = document.createElement('div');
        particle.style.cssText = `
            position: absolute;
            width: ${Math.random() * 3 + 1}px;
            height: ${Math.random() * 3 + 1}px;
            background: rgba(167, 139, 250, ${Math.random() * 0.3 + 0.1});
            border-radius: 50%;
            left: ${Math.random() * 100}%;
            top: ${Math.random() * 100}%;
            pointer-events: none;
            animation: particleFloat ${Math.random() * 10 + 10}s ease-in-out infinite;
            animation-delay: ${Math.random() * -10}s;
        `;
        hero.style.position = 'relative';
        hero.appendChild(particle);
    }

    const style = document.createElement('style');
    style.textContent = `
        @keyframes particleFloat {
            0%, 100% { transform: translate(0, 0) scale(1); opacity: 0.5; }
            25% { transform: translate(${Math.random() * 40 - 20}px, ${Math.random() * -60}px) scale(1.5); opacity: 0.8; }
            50% { transform: translate(${Math.random() * 40 - 20}px, ${Math.random() * -30}px) scale(0.8); opacity: 0.3; }
            75% { transform: translate(${Math.random() * 40 - 20}px, ${Math.random() * -50}px) scale(1.2); opacity: 0.6; }
        }
    `;
    document.head.appendChild(style);
})();
