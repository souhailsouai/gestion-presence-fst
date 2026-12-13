import unittest
from fst_shell_harness import Harness

class S2Mode(unittest.TestCase):
    """À partir du 12/12/2026 le site est au S2 : rien du S1 dans le menu."""
    def test_menu_au_s2(self):
        h=Harness(1280,900,today='2026-12-13');self.addCleanup(h.close);h.login_fixture()
        h.page.wait_for_timeout(600)
        nav=h.page.evaluate("[...document.querySelectorAll('#fst-sidebar-nav [data-tab]')].filter(b=>b.offsetWidth).map(b=>b.dataset.tab+'='+b.textContent.trim())")
        self.assertIn('semestres=Semestre 2 (S2)',nav)
        self.assertFalse(any(x.startswith('presence-lpc3') or x.startswith('planning-v16') for x in nav),nav)
        h.page.evaluate("switchTab('semestres')");h.page.wait_for_timeout(200)
        self.assertEqual(h.page.evaluate("document.getElementById('fst-page-title').textContent"),'Semestre 2 (S2)')
        self.assertEqual(h.errors,[])

if __name__=='__main__':unittest.main()
