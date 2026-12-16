import unittest
import uuid
from presence import heartbeat, active


class PresenceTest(unittest.TestCase):
    def test_change_name_and_expire(self):
        active.clear()
        a, b = str(uuid.uuid4()), str(uuid.uuid4())
        self.assertEqual(heartbeat(dict(install=a, name="A"), 0)['online'], 1)
        self.assertEqual(heartbeat(dict(install=a, name="New"), 5)['online'], 1)
        self.assertEqual(active[a][0], "New")
        self.assertEqual(heartbeat(dict(install=b, name="B"), 10)['online'], 2)
        self.assertEqual(heartbeat(dict(install=b, name="B"), 155)['online'], 1)
